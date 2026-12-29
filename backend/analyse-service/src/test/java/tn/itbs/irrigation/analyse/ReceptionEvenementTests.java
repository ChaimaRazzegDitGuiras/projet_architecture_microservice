package tn.itbs.irrigation.analyse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tn.itbs.irrigation.analyse.events.ObservationOliveraieCreee;
import tn.itbs.irrigation.analyse.repositories.EvenementTraiteRepository;
import tn.itbs.irrigation.analyse.repositories.ObservationLocaleRepository;
import tn.itbs.irrigation.analyse.services.ObservationConsumer;

/** Pas de transaction de test ici : on verifie que le service enregistre tout ou rien. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:evenements;MODE=MySQL")
class ReceptionEvenementTests {

	@Autowired
	private ObservationConsumer consumer;
	@Autowired
	private EvenementTraiteRepository evenements;
	@Autowired
	private ObservationLocaleRepository observations;

	@BeforeEach
	void vider() {
		evenements.deleteAll();
		observations.deleteAll();
	}

	private ObservationOliveraieCreee evenement(int version, Long parcelleId) {
		return new ObservationOliveraieCreee(UUID.randomUUID(), "ObservationOliveraieCreee", version, Instant.now(),
				12L, 3L, parcelleId, "HUMIDITE_SOL", 16.0, "%");
	}

	@Test
	void copieLObservationRecue() {
		consumer.recevoir(evenement(1, 7L));

		assertThat(observations.findById(12L)).hasValueSatisfying(copie -> {
			assertThat(copie.getParcelleId()).isEqualTo(7);
			assertThat(copie.getValeur()).isEqualTo(16);
		});
	}

	@Test
	void ignoreUnEvenementDejaTraite() {
		ObservationOliveraieCreee evenement = evenement(1, 7L);
		consumer.recevoir(evenement);
		observations.deleteAll();

		consumer.recevoir(evenement);

		assertThat(observations.count()).isZero();
		assertThat(evenements.count()).isEqualTo(1);
	}

	@Test
	void nEnregistreRienSiLEvenementEstInvalide() {
		assertThatThrownBy(() -> consumer.recevoir(evenement(2, 7L))).hasMessageContaining("non reconnu");
		assertThatThrownBy(() -> consumer.recevoir(evenement(1, null))).isNotNull();

		assertThat(evenements.count()).isZero();
		assertThat(observations.count()).isZero();
	}

}
