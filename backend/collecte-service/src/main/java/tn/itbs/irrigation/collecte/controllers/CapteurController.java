package tn.itbs.irrigation.collecte.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.collecte.dtos.CapteurDto;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;
import tn.itbs.irrigation.collecte.services.CapteurService;

@RestController
@RequestMapping("/api/capteurs")
@RequiredArgsConstructor
public class CapteurController {

	private final CapteurService capteurService;

	@GetMapping
	public List<CapteurDto> rechercher(@RequestParam(required = false) TypeCapteur type,
			@RequestParam(required = false) Long parcelleId, @RequestParam(required = false) String recherche) {
		return capteurService.rechercher(type, parcelleId, recherche);
	}

	@GetMapping("/{id}")
	public CapteurDto consulter(@PathVariable Long id) {
		return capteurService.consulter(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CapteurDto ajouter(@RequestBody @Valid CapteurDto capteur) {
		return capteurService.ajouter(capteur);
	}

	@PutMapping("/{id}")
	public CapteurDto modifier(@PathVariable Long id, @RequestBody @Valid CapteurDto capteur) {
		return capteurService.modifier(id, capteur);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		capteurService.supprimer(id);
	}

}
