package tn.itbs.irrigation.collecte.dtos;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.Observation;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;

/**
 * A la creation, seuls capteurId et valeur sont obligatoires : l'unite vient du type de capteur
 * et la date est celle du serveur. typeCapteur et parcelleId sont des informations de lecture.
 */
public record ObservationDto(
		Long id,
		@NotNull Long capteurId,
		@NotNull Double valeur,
		String unite,
		@PastOrPresent Instant date,
		TypeCapteur typeCapteur,
		Long parcelleId) {

	public static ObservationDto toDto(Observation observation, Capteur capteur) {
		return new ObservationDto(observation.getId(), observation.getCapteurId(), observation.getValeur(),
				observation.getUnite(), observation.getDate(), capteur.getType(), capteur.getParcelleId());
	}

}
