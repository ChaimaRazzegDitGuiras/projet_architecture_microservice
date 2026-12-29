package tn.itbs.irrigation.analyse.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "modeles")
public class Modele {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String type;

	@Column(nullable = false, unique = true, length = 20)
	private String version;

	/** Sans Machine Learning, c'est la date a laquelle le modele a ete parametre. */
	@Column(name = "date_apprentissage", nullable = false)
	private LocalDate dateApprentissage;

	/** Vide tant que le modele n'a pas ete compare a des mesures de terrain. */
	@Column(name = "precision_modele")
	private Double precision;

}
