package tn.itbs.irrigation.gateway.filters;

import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Filtre personnalise : donne a chaque requete un identifiant unique (Correlation ID),
 * le transmet au microservice appele, le renvoie au client et journalise l'appel.
 */
@Component
public class TrackingFilter implements GlobalFilter, Ordered {

	public static final String CORRELATION_ID = "X-Correlation-Id";

	private static final Logger logger = LoggerFactory.getLogger(TrackingFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		long debut = System.currentTimeMillis();
		String methode = exchange.getRequest().getMethod().name();
		String chemin = exchange.getRequest().getURI().getPath();
		String correlationId = lireOuGenerer(exchange.getRequest());

		// Pre-filtre : le microservice recoit l'identifiant
		ServerHttpRequest requete = exchange.getRequest().mutate()
				.header(CORRELATION_ID, correlationId)
				.build();

		// Post-filtre : la reponse contient le meme identifiant
		exchange.getResponse().beforeCommit(() -> {
			exchange.getResponse().getHeaders().set(CORRELATION_ID, correlationId);
			return Mono.empty();
		});

		return chain.filter(exchange.mutate().request(requete).build())
				.doFinally(signal -> logger.info("[{}] {} {} -> {} ({} ms)", correlationId, methode, chemin,
						exchange.getResponse().getStatusCode(), System.currentTimeMillis() - debut));
	}

	private String lireOuGenerer(ServerHttpRequest requete) {
		String existant = requete.getHeaders().getFirst(CORRELATION_ID);
		return StringUtils.hasText(existant) ? existant : UUID.randomUUID().toString();
	}

	@Override
	public int getOrder() {
		return Ordered.HIGHEST_PRECEDENCE;
	}

}
