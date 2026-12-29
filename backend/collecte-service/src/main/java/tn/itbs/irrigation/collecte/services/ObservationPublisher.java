package tn.itbs.irrigation.collecte.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.collecte.config.RabbitConfig;
import tn.itbs.irrigation.collecte.events.ObservationOliveraieCreee;

@Component
@RequiredArgsConstructor
public class ObservationPublisher {

	private static final Logger logger = LoggerFactory.getLogger(ObservationPublisher.class);

	private final RabbitTemplate rabbitTemplate;

	/** Publie seulement apres l'enregistrement en base : on n'annonce jamais une mesure annulee. */
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void publier(ObservationOliveraieCreee evenement) {
		try {
			rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.CLE_OBSERVATION, evenement);
			logger.info("Evenement {} publie pour l'observation {}", evenement.eventId(), evenement.observationId());
		} catch (AmqpException e) {
			// La mesure est deja en base : une panne de RabbitMQ ne doit pas faire echouer la requete
			logger.error("Evenement {} non publie pour l'observation {} : {}", evenement.eventId(),
					evenement.observationId(), e.getMessage());
		}
	}

}
