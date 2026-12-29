package tn.itbs.irrigation.collecte.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;

public record CapteurDto(
		Long id,
		@NotNull TypeCapteur type,
		@NotNull @Positive Long parcelleId,
		@NotBlank @Size(max = 255) String localisation) {

	public static CapteurDto toDto(Capteur capteur) {
		return new CapteurDto(capteur.getId(), capteur.getType(), capteur.getParcelleId(), capteur.getLocalisation());
	}

	public Capteur toEntity() {
		Capteur capteur = new Capteur();
		capteur.setType(type);
		capteur.setParcelleId(parcelleId);
		capteur.setLocalisation(localisation);
		return capteur;
	}

}
