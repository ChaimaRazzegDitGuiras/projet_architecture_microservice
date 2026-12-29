package tn.itbs.irrigation.analyse.dtos;

import jakarta.validation.constraints.NotNull;

/** Sans version precisee, le modele v2 est utilise. */
public record DemandeRecommandationDto(@NotNull Long parcelleId, String versionModele) {

	public DemandeRecommandationDto {
		versionModele = versionModele != null ? versionModele : "v2";
	}

}
