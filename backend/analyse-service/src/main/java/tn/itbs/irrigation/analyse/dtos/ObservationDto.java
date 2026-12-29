package tn.itbs.irrigation.analyse.dtos;

import java.time.Instant;

/** Observation renvoyee par collecte-service. */
public record ObservationDto(Long id, Long capteurId, Double valeur, String unite, Instant date, String typeCapteur,
		Long parcelleId) {
}
