package tn.itbs.irrigation.analyse.dtos;

import tn.itbs.irrigation.analyse.entities.Fiabilite;

/** Resultat d'un modele. Si le calcul est impossible, quantiteEau est vide et message explique pourquoi. */
public record ComparaisonDto(String versionModele, Double quantiteEau, Double besoinNet, Fiabilite fiabilite,
		String message) {
}
