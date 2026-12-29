package tn.itbs.irrigation.analyse.services;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.calcul.ModeleCalcul;
import tn.itbs.irrigation.analyse.dtos.ObservationDto;
import tn.itbs.irrigation.analyse.dtos.ObservationsRecues;
import tn.itbs.irrigation.analyse.entities.ObservationLocale;
import tn.itbs.irrigation.analyse.feign.CollecteFeign;
import tn.itbs.irrigation.analyse.repositories.ObservationLocaleRepository;

/** Seul point d'acces aux observations de collecte-service. */
@Service
@RequiredArgsConstructor
public class CollecteService {

	private static final Logger logger = LoggerFactory.getLogger(CollecteService.class);

	private final CollecteFeign collecteFeign;
	private final ObservationLocaleRepository observationLocaleRepository;

	/**
	 * Retry entoure CircuitBreaker : chaque essai est compte par le disjoncteur.
	 * Le fallback est seulement sur Retry ; sur CircuitBreaker, il cacherait l'erreur et empecherait les nouveaux essais.
	 */
	@Retry(name = "collecte", fallbackMethod = "observationsLocales")
	@CircuitBreaker(name = "collecte")
	public ObservationsRecues dernieresObservations(Long parcelleId) {
		return new ObservationsRecues(collecteFeign.dernieres(parcelleId, ModeleCalcul.HORIZON_JOURS), false);
	}

	/** Collecte ne repond pas : on utilise les copies recues par RabbitMQ. */
	ObservationsRecues observationsLocales(Long parcelleId, Exception erreur) {
		logger.warn("Collecte indisponible, utilisation des copies locales pour la parcelle {} : {}", parcelleId,
				erreur.toString());
		Instant debut = Instant.now().minus(Duration.ofDays(ModeleCalcul.HORIZON_JOURS));
		List<ObservationDto> copies = observationLocaleRepository
				.findByParcelleIdAndDateGreaterThanEqual(parcelleId, debut).stream().map(this::toDto).toList();
		return new ObservationsRecues(copies, true);
	}

	private ObservationDto toDto(ObservationLocale o) {
		return new ObservationDto(o.getId(), o.getCapteurId(), o.getValeur(), o.getUnite(), o.getDate(),
				o.getTypeCapteur(), o.getParcelleId());
	}

}
