package tn.itbs.irrigation.analyse.calcul;

import java.time.Instant;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

import tn.itbs.irrigation.analyse.dtos.ObservationDto;

/**
 * Mesures d'une parcelle resumees pour le calcul.
 *
 * @param et0Moyenne      evapotranspiration de reference moyenne (mm/jour), null si aucune mesure
 * @param dateEt0         derniere mesure d'ET0
 * @param pluie           pluie totale de la periode (mm)
 * @param humiditeSol     derniere humidite du sol (%), null si aucune mesure
 * @param dateHumidite    date de cette mesure
 * @param pluieApresMesureSol pluie tombee apres cette mesure (mm)
 */
public record DonneesHydriques(Double et0Moyenne, Instant dateEt0, double pluie, Double humiditeSol,
		Instant dateHumidite, double pluieApresMesureSol) {

	public static DonneesHydriques depuis(List<ObservationDto> observations) {
		List<ObservationDto> et0 = duType(observations, "STATION_ET0");
		List<ObservationDto> pluies = duType(observations, "PLUVIOMETRE");
		// Plusieurs sondes : moyenne de la derniere valeur de chacune
		Collection<ObservationDto> sol = duType(observations, "HUMIDITE_SOL").stream()
				.collect(Collectors.toMap(ObservationDto::capteurId, o -> o,
						BinaryOperator.maxBy(Comparator.comparing(ObservationDto::date))))
				.values();
		Instant dateSol = plusRecente(sol);

		return new DonneesHydriques(
				et0.isEmpty() ? null : moyenne(et0),
				plusRecente(et0),
				hauteurDePluie(pluies),
				sol.isEmpty() ? null : moyenne(sol),
				dateSol,
				dateSol == null ? 0
						: hauteurDePluie(pluies.stream().filter(o -> o.date().isAfter(dateSol)).toList(),
								nombreDeCapteurs(pluies)));
	}

	private static List<ObservationDto> duType(List<ObservationDto> observations, String type) {
		return observations.stream().filter(o -> type.equals(o.typeCapteur())).toList();
	}

	private static double moyenne(Collection<ObservationDto> observations) {
		return observations.stream().mapToDouble(ObservationDto::valeur).average().orElseThrow();
	}

	private static Instant plusRecente(Collection<ObservationDto> observations) {
		return observations.stream().map(ObservationDto::date).max(Comparator.naturalOrder()).orElse(null);
	}

	private static double hauteurDePluie(List<ObservationDto> pluies) {
		return hauteurDePluie(pluies, nombreDeCapteurs(pluies));
	}

	/** Les releves d'un pluviometre s'additionnent, mais deux pluviometres mesurent la meme pluie. */
	private static double hauteurDePluie(List<ObservationDto> pluies, long nombreDeCapteurs) {
		return nombreDeCapteurs == 0 ? 0
				: pluies.stream().mapToDouble(ObservationDto::valeur).sum() / nombreDeCapteurs;
	}

	private static long nombreDeCapteurs(List<ObservationDto> observations) {
		return observations.stream().map(ObservationDto::capteurId).distinct().count();
	}

}
