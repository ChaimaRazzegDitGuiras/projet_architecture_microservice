package tn.itbs.irrigation.collecte.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "observations", indexes = @Index(name = "idx_capteur_date", columnList = "capteur_id, date_observation"))
public class Observation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "capteur_id", nullable = false)
	private Long capteurId;

	@Column(nullable = false)
	private Double valeur;

	@Column(nullable = false, length = 20)
	private String unite;

	@Column(name = "date_observation", nullable = false)
	private Instant date;

}
