package tn.itbs.irrigation.analyse.services;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.config.RabbitConfig;
import tn.itbs.irrigation.analyse.entities.EvenementTraite;
import tn.itbs.irrigation.analyse.entities.ObservationLocale;
import tn.itbs.irrigation.analyse.events.ObservationOliveraieCreee;
import tn.itbs.irrigation.analyse.repositories.EvenementTraiteRepository;
import tn.itbs.irrigation.analyse.repositories.ObservationLocaleRepository;

@Component
@RequiredArgsConstructor
public class ObservationConsumer {

	private static final Logger logger = LoggerFactory.getLogger(ObservationConsumer.class);

	private final EvenementTraiteRepository evenementTraiteRepository;
	private final ObservationLocaleRepository observationLocaleRepository;

	/**
	 * L'evenement et l'observation sont enregistres dans la meme transaction : tout ou rien.
	 * En cas d'erreur, le message est reessaye puis envoye dans la file d'erreurs.
	 */
	@RabbitListener(queues = RabbitConfig.QUEUE)
	@Transactional
	public void recevoir(ObservationOliveraieCreee evenement) {
		if (evenement.eventId() == null || !ObservationOliveraieCreee.TYPE.equals(evenement.eventType())
				|| evenement.version() != ObservationOliveraieCreee.VERSION) {
			throw new IllegalArgumentException("Evenement non reconnu : " + evenement);
		}
		if (evenementTraiteRepository.existsById(evenement.eventId())) {
			logger.info("Evenement {} deja traite : ignore", evenement.eventId());
			return;
		}
		evenementTraiteRepository.save(new EvenementTraite(evenement.eventId(), Instant.now()));

		ObservationLocale observation = new ObservationLocale();
		observation.setId(evenement.observationId());
		observation.setCapteurId(evenement.capteurId());
		observation.setParcelleId(evenement.parcelleId());
		observation.setTypeCapteur(evenement.typeCapteur());
		observation.setValeur(evenement.valeur());
		observation.setUnite(evenement.unite());
		observation.setDate(evenement.occurredAt());
		observationLocaleRepository.save(observation);
		logger.info("Evenement {} recu : observation {} copiee", evenement.eventId(), evenement.observationId());
	}

}
