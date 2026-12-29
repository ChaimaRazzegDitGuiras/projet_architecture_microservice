package tn.itbs.irrigation.analyse.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Trace des evenements deja recus : RabbitMQ peut livrer deux fois le meme message. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "evenements_traites")
public class EvenementTraite {

	@Id
	@Column(name = "event_id")
	private UUID eventId;

	@Column(name = "date_traitement", nullable = false)
	private Instant dateTraitement;

}
