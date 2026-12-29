package tn.itbs.irrigation.collecte.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "collecte.exchange";
	public static final String CLE_OBSERVATION = "observation.oliveraie.creee";

	@Bean
	TopicExchange collecteExchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	JacksonJsonMessageConverter convertisseurJson() {
		return new JacksonJsonMessageConverter();
	}

}
