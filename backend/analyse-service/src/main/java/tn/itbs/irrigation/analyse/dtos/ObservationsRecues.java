package tn.itbs.irrigation.analyse.dtos;

import java.util.List;

/** @param copieLocale vrai si Collecte est en panne et que les mesures viennent de la base d'Analyse */
public record ObservationsRecues(List<ObservationDto> observations, boolean copieLocale) {
}
