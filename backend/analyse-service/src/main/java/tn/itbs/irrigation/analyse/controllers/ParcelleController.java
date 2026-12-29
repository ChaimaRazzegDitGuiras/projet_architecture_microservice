package tn.itbs.irrigation.analyse.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.dtos.ParcelleDto;
import tn.itbs.irrigation.analyse.services.ParcelleService;

@RestController
@RequestMapping("/api/parcelles")
@RequiredArgsConstructor
public class ParcelleController {

	private final ParcelleService parcelleService;

	@GetMapping
	public List<ParcelleDto> lister() {
		return parcelleService.lister();
	}

	@GetMapping("/{id}")
	public ParcelleDto consulter(@PathVariable Long id) {
		return parcelleService.consulter(id);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ParcelleDto ajouter(@RequestBody @Valid ParcelleDto parcelle) {
		return parcelleService.ajouter(parcelle);
	}

	@PutMapping("/{id}")
	public ParcelleDto modifier(@PathVariable Long id, @RequestBody @Valid ParcelleDto parcelle) {
		return parcelleService.modifier(id, parcelle);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void supprimer(@PathVariable Long id) {
		parcelleService.supprimer(id);
	}

}
