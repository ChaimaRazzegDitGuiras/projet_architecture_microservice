package tn.itbs.irrigation.collecte.services;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.collecte.dtos.ObservationDto;
import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.Observation;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;
import tn.itbs.irrigation.collecte.events.ObservationOliveraieCreee;
import tn.itbs.irrigation.collecte.repositories.CapteurRepository;
import tn.itbs.irrigation.collecte.repositories.ObservationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ObservationService {

	private final ObservationRepository observationRepository;
	private final CapteurRepository capteurRepository;
	private final ApplicationEventPublisher evenements;

	public ObservationDto ajouter(ObservationDto dto) {
		Capteur capteur = capteurRepository.findById(dto.capteurId()).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur introuvable : " + dto.capteurId()));
		verifier(dto, capteur.getType());

		Observation observation = new Observation();
		observation.setCapteurId(capteur.getId());
		observation.setValeur(dto.valeur());
		observation.setUnite(capteur.getType().getUnite());
		observation.setDate(dto.date() != null ? dto.date() : Instant.now());
		observationRepository.save(observation);
		evenements.publishEvent(evenement(observation, capteur));
		return ObservationDto.toDto(observation, capteur);
	}

	@Transactional(readOnly = true)
	public Page<ObservationDto> historique(Long parcelleId, Long capteurId, Instant debut, Instant fin,
			Pageable pageable) {
		return observationRepository.rechercher(parcelleId, capteurId, debut, fin, pageable);
	}

	/** Toutes les observations d'une parcelle sur les derniers jours : c'est ce dont Analyse a besoin. */
	@Transactional(readOnly = true)
	public List<ObservationDto> dernieres(Long parcelleId, int jours) {
		Instant debut = Instant.now().minus(Duration.ofDays(jours));
		return observationRepository.rechercher(parcelleId, null, debut, null, Pageable.unpaged()).getContent();
	}

	private ObservationOliveraieCreee evenement(Observation observation, Capteur capteur) {
		return new ObservationOliveraieCreee(UUID.randomUUID(), ObservationOliveraieCreee.TYPE,
				ObservationOliveraieCreee.VERSION, observation.getDate(), observation.getId(), capteur.getId(),
				capteur.getParcelleId(), capteur.getType().name(), observation.getValeur(), observation.getUnite());
	}

	private void verifier(ObservationDto dto, TypeCapteur type) {
		if (dto.unite() != null && !dto.unite().equals(type.getUnite())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Unite attendue pour " + type + " : " + type.getUnite());
		}
		if (!type.accepte(dto.valeur())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Valeur hors limites pour " + type
					+ " : entre " + type.getMin() + " et " + type.getMax() + " " + type.getUnite());
		}
	}

}
