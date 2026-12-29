package tn.itbs.irrigation.analyse.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** File d'Analyse, avec une file d'erreurs (DLQ) pour les messages impossibles a traiter. */
@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "collecte.exchange";
	public static final String CLE_OBSERVATION = "observation.oliveraie.creee";
	public static final String QUEUE = "analyse.observation.queue";
	public static final String DLX = "analyse.dlx";
	public static final String DLQ = "analyse.observation.dlq";

	@Bean
	TopicExchange collecteExchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	Queue observationQueue() {
		return QueueBuilder.durable(QUEUE)
				.withArgument("x-dead-letter-exchange", DLX)
				.withArgument("x-dead-letter-routing-key", DLQ)
				.build();
	}

	@Bean
	Binding observationBinding(Queue observationQueue, TopicExchange collecteExchange) {
		return BindingBuilder.bind(observationQueue).to(collecteExchange).with(CLE_OBSERVATION);
	}

	@Bean
	DirectExchange deadLetterExchange() {
		return new DirectExchange(DLX);
	}

	@Bean
	Queue deadLetterQueue() {
		return QueueBuilder.durable(DLQ).build();
	}

	@Bean
	Binding deadLetterBinding(Queue deadLetterQueue, DirectExchange deadLetterExchange) {
		return BindingBuilder.bind(deadLetterQueue).to(deadLetterExchange).with(DLQ);
	}

	@Bean
	JacksonJsonMessageConverter convertisseurJson() {
		return new JacksonJsonMessageConverter();
	}

}
