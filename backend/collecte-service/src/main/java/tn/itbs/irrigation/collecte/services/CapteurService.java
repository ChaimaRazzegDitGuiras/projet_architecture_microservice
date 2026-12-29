package tn.itbs.irrigation.collecte.services;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.collecte.dtos.CapteurDto;
import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;
import tn.itbs.irrigation.collecte.repositories.CapteurRepository;
import tn.itbs.irrigation.collecte.repositories.ObservationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class CapteurService {

	private final CapteurRepository capteurRepository;
	private final ObservationRepository observationRepository;

	@Transactional(readOnly = true)
	public List<CapteurDto> rechercher(TypeCapteur type, Long parcelleId, String recherche) {
		return capteurRepository.rechercher(type, parcelleId, recherche).stream().map(CapteurDto::toDto).toList();
	}

	@Transactional(readOnly = true)
	public CapteurDto consulter(Long id) {
		return CapteurDto.toDto(trouver(id));
	}

	public CapteurDto ajouter(CapteurDto dto) {
		return CapteurDto.toDto(capteurRepository.save(dto.toEntity()));
	}

	public CapteurDto modifier(Long id, CapteurDto dto) {
		Capteur capteur = trouver(id);
		boolean changeLeSensDesMesures = capteur.getType() != dto.type()
				|| !capteur.getParcelleId().equals(dto.parcelleId());
		if (changeLeSensDesMesures && observationRepository.existsByCapteurId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Le type et la parcelle ne sont plus modifiables : ce capteur a des observations");
		}
		capteur.setType(dto.type());
		capteur.setParcelleId(dto.parcelleId());
		capteur.setLocalisation(dto.localisation());
		return CapteurDto.toDto(capteur);
	}

	public void supprimer(Long id) {
		Capteur capteur = trouver(id);
		if (observationRepository.existsByCapteurId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Suppression impossible : ce capteur a des observations");
		}
		capteurRepository.delete(capteur);
	}

	private Capteur trouver(Long id) {
		return capteurRepository.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur introuvable : " + id));
	}

}
