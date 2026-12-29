package tn.itbs.irrigation.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker.State;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import tn.itbs.irrigation.analyse.dtos.ObservationDto;
import tn.itbs.irrigation.analyse.dtos.ParcelleDto;
import tn.itbs.irrigation.analyse.dtos.RecommandationDto;
import tn.itbs.irrigation.analyse.entities.Fiabilite;
import tn.itbs.irrigation.analyse.entities.ObservationLocale;
import tn.itbs.irrigation.analyse.feign.CollecteFeign;
import tn.itbs.irrigation.analyse.repositories.ObservationLocaleRepository;
import tn.itbs.irrigation.analyse.services.ParcelleService;
import tn.itbs.irrigation.analyse.services.RecommandationService;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:panne;MODE=MySQL")
class PanneCollecteTests {

	@Autowired
	private RecommandationService recommandationService;
	@Autowired
	private ParcelleService parcelleService;
	@Autowired
	private ObservationLocaleRepository observationsLocales;
	@Autowired
	private CircuitBreakerRegistry disjoncteurs;
	@MockitoBean
	private CollecteFeign collecteFeign;

	private CircuitBreaker disjoncteur;
	private Long parcelleId;

	@BeforeEach
	void mettreCollecteEnPanne() {
		disjoncteur = disjoncteurs.circuitBreaker("collecte");
		disjoncteur.reset();
		observationsLocales.deleteAll();
		parcelleId = parcelleService
				.ajouter(new ParcelleDto(null, "Oliveraie", 2.0, null, null, null, null, null, null)).id();
		when(collecteFeign.dernieres(anyLong(), anyInt())).thenThrow(mock(FeignException.class));
	}

	private void copie(long id, String type, double valeur, int heures) {
		ObservationLocale copie = new ObservationLocale();
		copie.setId(id);
		copie.setCapteurId(id);
		copie.setParcelleId(parcelleId);
		copie.setTypeCapteur(type);
		copie.setValeur(valeur);
		copie.setUnite("-");
		copie.setDate(Instant.now().minus(Duration.ofHours(heures)));
		observationsLocales.save(copie);
	}

	private void copiesCompletes() {
		copie(1, "STATION_ET0", 5, 3);
		copie(2, "PLUVIOMETRE", 5, 3);
		copie(3, "HUMIDITE_SOL", 16, 5);
	}

	@Test
	void calculeAvecLesCopiesLocalesApresTroisEssais() {
		copiesCompletes();

		RecommandationDto recommandation = recommandationService.generer(parcelleId, "v2");

		verify(collecteFeign, times(3)).dernieres(parcelleId, 7);
		assertThat(recommandation.quantiteEau()).isEqualTo(242.2);
		assertThat(recommandation.fiabilite()).isEqualTo(Fiabilite.DEGRADEE);
		assertThat(recommandation.justification()).contains("Collecte est indisponible", "5 h");
		assertThat(recommandationService.comparer(parcelleId)).allMatch(c -> c.fiabilite() == Fiabilite.DEGRADEE);
	}

	@Test
	void refuseSiLesCopiesLocalesNeSuffisentPas() {
		copie(3, "HUMIDITE_SOL", 16, 5);

		assertThatThrownBy(() -> recommandationService.generer(parcelleId, "v1"))
				.hasMessageContaining("503").hasMessageContaining("copies locales").hasMessageContaining("ET0");
	}

	@Test
	void ouvreLeDisjoncteurPuisLeRefermeQuandCollecteRevient() throws Exception {
		copiesCompletes();
		recommandationService.generer(parcelleId, "v2");
		recommandationService.generer(parcelleId, "v2");
		assertThat(disjoncteur.getState()).isEqualTo(State.OPEN);

		// Disjoncteur ouvert : Collecte n'est plus appele
		clearInvocations(collecteFeign);
		assertThat(recommandationService.generer(parcelleId, "v2").fiabilite()).isEqualTo(Fiabilite.DEGRADEE);
		verifyNoInteractions(collecteFeign);

		// Collecte revient
		doReturn(List.of(new ObservationDto(1L, 1L, 5.0, "mm/jour", Instant.now(), "STATION_ET0", parcelleId)))
				.when(collecteFeign).dernieres(parcelleId, 7);
		Thread.sleep(400);
		assertThat(recommandationService.generer(parcelleId, "v1").fiabilite()).isEqualTo(Fiabilite.NORMALE);
		recommandationService.generer(parcelleId, "v1");
		assertThat(disjoncteur.getState()).isEqualTo(State.CLOSED);
	}

}
