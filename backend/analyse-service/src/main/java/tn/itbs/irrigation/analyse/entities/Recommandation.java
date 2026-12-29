package tn.itbs.irrigation.analyse.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "recommandations")
public class Recommandation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "parcelle_id", nullable = false)
	private Long parcelleId;

	/** Volume d'eau a apporter, en m3. */
	@Column(name = "quantite_eau", nullable = false)
	private Double quantiteEau;

	@Column(nullable = false, length = 2000)
	private String justification;

	@Column(name = "date_calcul", nullable = false)
	private Instant dateCalcul;

	@Column(name = "version_modele", nullable = false, length = 20)
	private String versionModele;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private Fiabilite fiabilite;

	/** Mesures et parametres du calcul, pour pouvoir expliquer et reproduire le resultat. */
	@Column(name = "parametres_utilises", nullable = false, length = 1000)
	private String parametresUtilises;

}
