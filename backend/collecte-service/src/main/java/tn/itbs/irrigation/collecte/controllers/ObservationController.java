package tn.itbs.irrigation.collecte.controllers;

import java.time.Instant;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.collecte.dtos.ObservationDto;
import tn.itbs.irrigation.collecte.services.ObservationService;

@RestController
@RequestMapping("/api/observations")
@RequiredArgsConstructor
public class ObservationController {

	private final ObservationService observationService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ObservationDto ajouter(@RequestBody @Valid ObservationDto observation) {
		return observationService.ajouter(observation);
	}

	@GetMapping
	public PagedModel<ObservationDto> historique(@RequestParam(required = false) Long parcelleId,
			@RequestParam(required = false) Long capteurId, @RequestParam(required = false) Instant debut,
			@RequestParam(required = false) Instant fin, @RequestParam(defaultValue = "0") @PositiveOrZero int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(200) int size) {
		return new PagedModel<>(
				observationService.historique(parcelleId, capteurId, debut, fin, PageRequest.of(page, size)));
	}

	@GetMapping("/dernieres")
	public List<ObservationDto> dernieres(@RequestParam Long parcelleId,
			@RequestParam(defaultValue = "7") @Min(1) @Max(30) int jours) {
		return observationService.dernieres(parcelleId, jours);
	}

}
