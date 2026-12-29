package tn.itbs.irrigation.analyse.controllers;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
import tn.itbs.irrigation.analyse.dtos.ComparaisonDto;
import tn.itbs.irrigation.analyse.dtos.DemandeRecommandationDto;
import tn.itbs.irrigation.analyse.dtos.RecommandationDto;
import tn.itbs.irrigation.analyse.services.RecommandationService;

@RestController
@RequestMapping("/api/recommandations")
@RequiredArgsConstructor
public class RecommandationController {

	private final RecommandationService recommandationService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public RecommandationDto generer(@RequestBody @Valid DemandeRecommandationDto demande) {
		return recommandationService.generer(demande.parcelleId(), demande.versionModele());
	}

	@GetMapping("/comparaison")
	public List<ComparaisonDto> comparer(@RequestParam Long parcelleId) {
		return recommandationService.comparer(parcelleId);
	}

	@GetMapping
	public PagedModel<RecommandationDto> historique(@RequestParam(required = false) Long parcelleId,
			@RequestParam(defaultValue = "0") @PositiveOrZero int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(200) int size) {
		return new PagedModel<>(recommandationService.historique(parcelleId, PageRequest.of(page, size)));
	}

	@GetMapping("/{id}")
	public RecommandationDto consulter(@PathVariable Long id) {
		return recommandationService.consulter(id);
	}

}
