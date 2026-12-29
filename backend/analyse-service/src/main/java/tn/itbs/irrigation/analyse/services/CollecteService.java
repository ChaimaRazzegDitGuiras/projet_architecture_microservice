package tn.itbs.irrigation.analyse.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.calcul.ModeleCalcul;
import tn.itbs.irrigation.analyse.dtos.ObservationDto;
import tn.itbs.irrigation.analyse.feign.CollecteFeign;

/** Seul point d'acces aux observations de collecte-service. */
@Service
@RequiredArgsConstructor
public class CollecteService {

	private final CollecteFeign collecteFeign;

	public List<ObservationDto> dernieresObservations(Long parcelleId) {
		try {
			return collecteFeign.dernieres(parcelleId, ModeleCalcul.HORIZON_JOURS);
		} catch (FeignException e) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Le service Collecte est indisponible", e);
		}
	}

}
