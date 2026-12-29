package tn.itbs.irrigation.analyse.calcul;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import tn.itbs.irrigation.analyse.dtos.ObservationDto;
import tn.itbs.irrigation.analyse.dtos.ParcelleDto;
import tn.itbs.irrigation.analyse.entities.Parcelle;

class BilanHydriqueTests {

	private static final Instant MAINTENANT = Instant.now();

	private final ModeleCalcul v1 = new ModeleClimatiqueV1();
	private final ModeleCalcul v2 = new ModeleSolV2();

	/** Oliveraie de 2 ha avec les parametres par defaut. */
	private Parcelle oliveraie() {
		Parcelle parcelle = new Parcelle();
		new ParcelleDto(null, "Oliveraie", 2.0, null, null, null, null, null, null).copierVers(parcelle);
		return parcelle;
	}

	private ObservationDto mesure(long capteurId, String type, double valeur, int heures) {
		return new ObservationDto(null, capteurId, valeur, null, MAINTENANT.minus(Duration.ofHours(heures)), type, 1L);
	}

	private DonneesHydriques mesures(double humidite) {
		return DonneesHydriques.depuis(List.of(mesure(1, "STATION_ET0", 5, 1), mesure(2, "PLUVIOMETRE", 5, 1),
				mesure(3, "HUMIDITE_SOL", humidite, 2)));
	}

	@Test
	void retrouveLExempleDeLaConception() {
		ResultatCalcul climatique = v1.calculer(oliveraie(), mesures(16));
		ResultatCalcul sol = v2.calculer(oliveraie(), mesures(16));

		assertThat(climatique.besoinNet()).isEqualTo(20.5);
		assertThat(climatique.quantiteEau()).isEqualTo(455.6);
		assertThat(sol.besoinNet()).isEqualTo(10.9);
		assertThat(sol.quantiteEau()).isEqualTo(242.2);
		assertThat(sol.justification()).contains("9,6 mm utilisables", "242,2 m³");
	}

	@Test
	void unSolSousLeSeuilDeStressAugmenteLaDose() {
		ResultatCalcul sol = v2.calculer(oliveraie(), mesures(14));

		assertThat(sol.besoinNet()).isEqualTo(34.9);
		assertThat(sol.justification()).contains("sous le seuil de stress");
	}

	@Test
	void neRecommandeJamaisUneQuantiteNegative() {
		ResultatCalcul sol = v2.calculer(oliveraie(), mesures(22));

		assertThat(sol.quantiteEau()).isZero();
		assertThat(sol.justification()).contains("Aucune irrigation");
	}

	@Test
	void ignoreLEauAuDessusDeLaCapaciteAuChamp() {
		Parcelle racinesCourtes = oliveraie();
		racinesCourtes.setProfondeurRacines(0.1);

		assertThat(v2.calculer(racinesCourtes, mesures(60)).besoinNet())
				.isEqualTo(v2.calculer(racinesCourtes, mesures(23)).besoinNet()).isPositive();
	}

	@Test
	void neCompteDansV2QueLaPluieTombeeApresLaMesureDuSol() {
		DonneesHydriques donnees = DonneesHydriques.depuis(List.of(mesure(1, "PLUVIOMETRE", 10, 48),
				mesure(1, "PLUVIOMETRE", 4, 1), mesure(2, "HUMIDITE_SOL", 16, 24)));

		assertThat(donnees.pluie()).isEqualTo(14);
		assertThat(donnees.pluieApresMesureSol()).isEqualTo(4);
	}

	@Test
	void combinePlusieursCapteursDuMemeType() {
		DonneesHydriques donnees = DonneesHydriques.depuis(List.of(mesure(1, "PLUVIOMETRE", 10, 5),
				mesure(2, "PLUVIOMETRE", 12, 5), mesure(3, "HUMIDITE_SOL", 30, 50), mesure(3, "HUMIDITE_SOL", 14, 9),
				mesure(4, "HUMIDITE_SOL", 18, 8)));

		assertThat(donnees.pluie()).isEqualTo(11);
		assertThat(donnees.humiditeSol()).isEqualTo(16);
	}

	@Test
	void refuseDeCalculerSansLesMesuresNecessaires() {
		DonneesHydriques sansEt0 = DonneesHydriques.depuis(List.of(mesure(3, "HUMIDITE_SOL", 16, 2)));
		DonneesHydriques sansSol = DonneesHydriques.depuis(List.of(mesure(1, "STATION_ET0", 5, 1)));

		assertThatThrownBy(() -> v1.calculer(oliveraie(), sansEt0)).hasMessageContaining("ET0");
		assertThatThrownBy(() -> v2.calculer(oliveraie(), sansSol)).hasMessageContaining("v1");
		assertThat(v1.calculer(oliveraie(), sansSol).besoinNet()).isEqualTo(24.5);
	}

}
