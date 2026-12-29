package tn.itbs.irrigation.analyse.entities;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Data;

/** Copie d'une observation de Collecte, recue par RabbitMQ. Elle porte le meme identifiant que l'originale. */
@Data
@Entity
@Table(name = "observations_locales", indexes = @Index(name = "idx_parcelle_date", columnList = "parcelle_id, date_observation"))
public class ObservationLocale {

	@Id
	private Long id;

	@Column(name = "capteur_id", nullable = false)
	private Long capteurId;

	@Column(name = "parcelle_id", nullable = false)
	private Long parcelleId;

	@Column(name = "type_capteur", nullable = false, length = 30)
	private String typeCapteur;

	@Column(nullable = false)
	private Double valeur;

	@Column(nullable = false, length = 20)
	private String unite;

	@Column(name = "date_observation", nullable = false)
	private Instant date;

}
