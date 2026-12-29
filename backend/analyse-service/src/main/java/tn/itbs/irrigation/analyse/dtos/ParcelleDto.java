package tn.itbs.irrigation.analyse.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.itbs.irrigation.analyse.entities.Parcelle;

/**
 * Seuls le nom et la surface sont obligatoires. Les autres parametres ont une valeur par defaut :
 * olivier irrigue (FAO-56, tables 12 et 22), sol sablo-limoneux (table 19) et goutte-a-goutte.
 */
public record ParcelleDto(
		Long id,
		@NotBlank @Size(max = 255) String nom,
		@NotNull @Positive @DecimalMax("10000") Double surface,
		@DecimalMin("0.1") @DecimalMax("1.5") Double kc,
		@DecimalMin("0.1") @DecimalMax("3") Double profondeurRacines,
		@DecimalMin("1") @DecimalMax("60") Double capaciteChamp,
		@DecimalMin("0") @DecimalMax("50") Double pointFletrissement,
		@DecimalMin("0.1") @DecimalMax("0.8") Double fractionEpuisement,
		@DecimalMin("0.3") @DecimalMax("1") Double efficience) {

	public ParcelleDto {
		kc = kc != null ? kc : 0.70;
		profondeurRacines = profondeurRacines != null ? profondeurRacines : 1.2;
		capaciteChamp = capaciteChamp != null ? capaciteChamp : 23.0;
		pointFletrissement = pointFletrissement != null ? pointFletrissement : 11.0;
		fractionEpuisement = fractionEpuisement != null ? fractionEpuisement : 0.65;
		efficience = efficience != null ? efficience : 0.90;
	}

	public static ParcelleDto toDto(Parcelle p) {
		return new ParcelleDto(p.getId(), p.getNom(), p.getSurface(), p.getKc(), p.getProfondeurRacines(),
				p.getCapaciteChamp(), p.getPointFletrissement(), p.getFractionEpuisement(), p.getEfficience());
	}

	public void copierVers(Parcelle p) {
		p.setNom(nom);
		p.setSurface(surface);
		p.setKc(kc);
		p.setProfondeurRacines(profondeurRacines);
		p.setCapaciteChamp(capaciteChamp);
		p.setPointFletrissement(pointFletrissement);
		p.setFractionEpuisement(fractionEpuisement);
		p.setEfficience(efficience);
	}

}
