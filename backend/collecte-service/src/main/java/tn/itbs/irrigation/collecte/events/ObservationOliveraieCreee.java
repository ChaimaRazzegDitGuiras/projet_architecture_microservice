package tn.itbs.irrigation.collecte.events;

import java.time.Instant;
import java.util.UUID;

/**
 * Evenement publie par Collecte quand une mesure est enregistree dans une oliveraie.
 * Cette classe existe dans les deux services : ils ne partagent que le format JSON.
 *
 * @param eventId    identifiant unique, pour ne pas traiter deux fois le meme evenement
 * @param version    version du format du message
 * @param occurredAt date de la mesure
 */
public record ObservationOliveraieCreee(UUID eventId, String eventType, int version, Instant occurredAt,
		Long observationId, Long capteurId, Long parcelleId, String typeCapteur, Double valeur, String unite) {

	public static final String TYPE = "ObservationOliveraieCreee";
	public static final int VERSION = 1;

}
