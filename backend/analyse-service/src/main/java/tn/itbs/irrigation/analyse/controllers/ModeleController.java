package tn.itbs.irrigation.analyse.controllers;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import tn.itbs.irrigation.analyse.entities.Modele;
import tn.itbs.irrigation.analyse.repositories.ModeleRepository;

@RestController
@RequestMapping("/api/modeles")
@RequiredArgsConstructor
public class ModeleController {

	private final ModeleRepository modeleRepository;

	@GetMapping
	public List<Modele> lister() {
		return modeleRepository.findAll(Sort.by("version"));
	}

}
