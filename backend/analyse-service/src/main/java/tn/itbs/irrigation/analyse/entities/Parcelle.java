package tn.itbs.irrigation.analyse.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

/** Une oliveraie et ses parametres agronomiques (configures, non mesures). */
@Data
@Entity
@Table(name = "parcelles")
public class Parcelle {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nom;

	/** Surface en hectares. */
	@Column(nullable = false)
	private Double surface;

	/** Coefficient cultural Kc (sans unite). */
	@Column(nullable = false)
	private Double kc;

	/** Profondeur des racines en metres. */
	@Column(name = "profondeur_racines", nullable = false)
	private Double profondeurRacines;

	/** Humidite du sol a la capacite au champ, en %. */
	@Column(name = "capacite_champ", nullable = false)
	private Double capaciteChamp;

	/** Humidite du sol au point de fletrissement, en %. */
	@Column(name = "point_fletrissement", nullable = false)
	private Double pointFletrissement;

	/** Part de la reserve utilisable sans stress (p de la FAO, sans unite). */
	@Column(name = "fraction_epuisement", nullable = false)
	private Double fractionEpuisement;

	/** Efficience du systeme d'irrigation (sans unite). */
	@Column(nullable = false)
	private Double efficience;

}
