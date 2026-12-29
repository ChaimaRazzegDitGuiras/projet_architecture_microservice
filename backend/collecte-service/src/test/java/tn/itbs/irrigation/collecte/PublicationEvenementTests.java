package tn.itbs.irrigation.collecte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;
import tn.itbs.irrigation.collecte.events.ObservationOliveraieCreee;
import tn.itbs.irrigation.collecte.repositories.CapteurRepository;
import tn.itbs.irrigation.collecte.repositories.ObservationRepository;

/** Pas de transaction de test ici : la publication n'a lieu qu'apres un vrai enregistrement. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:evenements;MODE=MySQL")
@AutoConfigureMockMvc
class PublicationEvenementTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private CapteurRepository capteurRepository;
	@Autowired
	private ObservationRepository observationRepository;
	@MockitoBean
	private RabbitTemplate rabbitTemplate;

	private Long capteurId;

	@BeforeEach
	void preparer() {
		observationRepository.deleteAll();
		Capteur capteur = new Capteur();
		capteur.setType(TypeCapteur.PLUVIOMETRE);
		capteur.setParcelleId(7L);
		capteur.setLocalisation("Entree");
		capteurId = capteurRepository.save(capteur).getId();
	}

	private ResultActions observer(double valeur) throws Exception {
		return mockMvc.perform(post("/api/observations").contentType(MediaType.APPLICATION_JSON)
				.content("{\"capteurId\":%d,\"valeur\":%s}".formatted(capteurId, valeur)));
	}

	@Test
	void annonceUneObservationEnregistree() throws Exception {
		observer(5).andExpect(status().isCreated());

		ArgumentCaptor<Object> message = ArgumentCaptor.forClass(Object.class);
		verify(rabbitTemplate).convertAndSend(eq("collecte.exchange"), eq("observation.oliveraie.creee"),
				message.capture());
		ObservationOliveraieCreee evenement = (ObservationOliveraieCreee) message.getValue();
		assertThat(evenement.eventId()).isNotNull();
		assertThat(evenement.observationId()).isEqualTo(observationRepository.findAll().get(0).getId());
		assertThat(evenement.parcelleId()).isEqualTo(7);
		assertThat(evenement.typeCapteur()).isEqualTo("PLUVIOMETRE");
		assertThat(evenement.valeur()).isEqualTo(5);
	}

	@Test
	void nAnnoncePasUneObservationRefusee() throws Exception {
		observer(-1).andExpect(status().isBadRequest());

		verifyNoInteractions(rabbitTemplate);
	}

	@Test
	void conserveLObservationSiRabbitMqEstEnPanne() throws Exception {
		doThrow(new AmqpConnectException(new RuntimeException("panne"))).when(rabbitTemplate)
				.convertAndSend(any(String.class), any(String.class), any(Object.class));

		observer(5).andExpect(status().isCreated());

		assertThat(observationRepository.count()).isEqualTo(1);
	}

}
