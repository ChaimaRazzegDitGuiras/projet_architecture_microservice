package tn.itbs.irrigation.analyse.services;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.dtos.ParcelleDto;
import tn.itbs.irrigation.analyse.entities.Parcelle;
import tn.itbs.irrigation.analyse.repositories.ParcelleRepository;
import tn.itbs.irrigation.analyse.repositories.RecommandationRepository;

@Service
@RequiredArgsConstructor
@Transactional
public class ParcelleService {

	private final ParcelleRepository parcelleRepository;
	private final RecommandationRepository recommandationRepository;

	@Transactional(readOnly = true)
	public List<ParcelleDto> lister() {
		return parcelleRepository.findAll(Sort.by("id")).stream().map(ParcelleDto::toDto).toList();
	}

	@Transactional(readOnly = true)
	public ParcelleDto consulter(Long id) {
		return ParcelleDto.toDto(trouver(id));
	}

	public ParcelleDto ajouter(ParcelleDto dto) {
		return enregistrer(new Parcelle(), dto);
	}

	public ParcelleDto modifier(Long id, ParcelleDto dto) {
		return enregistrer(trouver(id), dto);
	}

	public void supprimer(Long id) {
		Parcelle parcelle = trouver(id);
		if (recommandationRepository.existsByParcelleId(id)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Suppression impossible : cette parcelle a des recommandations");
		}
		parcelleRepository.delete(parcelle);
	}

	Parcelle trouver(Long id) {
		return parcelleRepository.findById(id).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle introuvable : " + id));
	}

	private ParcelleDto enregistrer(Parcelle parcelle, ParcelleDto dto) {
		if (dto.capaciteChamp() <= dto.pointFletrissement()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"La capacité au champ doit être supérieure au point de flétrissement");
		}
		dto.copierVers(parcelle);
		return ParcelleDto.toDto(parcelleRepository.save(parcelle));
	}

}
