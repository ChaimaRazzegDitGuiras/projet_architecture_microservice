package tn.itbs.irrigation.analyse.dtos;

import java.time.Instant;

import tn.itbs.irrigation.analyse.entities.Fiabilite;
import tn.itbs.irrigation.analyse.entities.Recommandation;

public record RecommandationDto(Long id, Long parcelleId, Double quantiteEau, String justification, Instant dateCalcul,
		String versionModele, Fiabilite fiabilite, String parametresUtilises) {

	public static RecommandationDto toDto(Recommandation r) {
		return new RecommandationDto(r.getId(), r.getParcelleId(), r.getQuantiteEau(), r.getJustification(),
				r.getDateCalcul(), r.getVersionModele(), r.getFiabilite(), r.getParametresUtilises());
	}

}
