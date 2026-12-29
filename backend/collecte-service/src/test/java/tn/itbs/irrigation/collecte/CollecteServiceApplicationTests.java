package tn.itbs.irrigation.collecte;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import tn.itbs.irrigation.collecte.entities.Capteur;
import tn.itbs.irrigation.collecte.entities.TypeCapteur;
import tn.itbs.irrigation.collecte.repositories.CapteurRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CollecteServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private CapteurRepository capteurRepository;

	private Long capteur(TypeCapteur type, long parcelleId, String localisation) {
		Capteur capteur = new Capteur();
		capteur.setType(type);
		capteur.setParcelleId(parcelleId);
		capteur.setLocalisation(localisation);
		return capteurRepository.save(capteur).getId();
	}

	private ResultActions envoyer(String json) throws Exception {
		return mockMvc.perform(post("/api/observations").contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private void observer(Long capteurId, double valeur, Instant date) throws Exception {
		envoyer("{\"capteurId\":%d,\"valeur\":%s,\"date\":\"%s\"}".formatted(capteurId, valeur, date))
				.andExpect(status().isCreated());
	}

	@Test
	void ajouteModifieEtSupprimeUnCapteur() throws Exception {
		mockMvc.perform(post("/api/capteurs").contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"HUMIDITE_SOL\",\"parcelleId\":1,\"localisation\":\"Rang 1\"}"))
				.andExpect(status().isCreated()).andExpect(jsonPath("$.id").isNumber());
		Long id = capteurRepository.findAll().get(0).getId();

		mockMvc.perform(put("/api/capteurs/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"HUMIDITE_SOL\",\"parcelleId\":2,\"localisation\":\"Rang 5\"}"))
				.andExpect(status().isOk()).andExpect(jsonPath("$.localisation").value("Rang 5"));
		mockMvc.perform(delete("/api/capteurs/" + id)).andExpect(status().isNoContent());
		mockMvc.perform(get("/api/capteurs/" + id)).andExpect(status().isNotFound());
	}

	@Test
	void refuseUnCapteurIncompletAvecUnMessageClair() throws Exception {
		mockMvc.perform(post("/api/capteurs").contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"HUMIDITE_SOL\",\"localisation\":\"\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(containsString("localisation")))
				.andExpect(jsonPath("$.detail").value(containsString("parcelleId")));
	}

	@Test
	void filtreLesCapteurs() throws Exception {
		capteur(TypeCapteur.HUMIDITE_SOL, 1, "Rang nord");
		capteur(TypeCapteur.PLUVIOMETRE, 1, "Entree");
		capteur(TypeCapteur.HUMIDITE_SOL, 2, "Rang sud");

		mockMvc.perform(get("/api/capteurs")).andExpect(jsonPath("$.length()").value(3));
		mockMvc.perform(get("/api/capteurs?type=HUMIDITE_SOL&parcelleId=1"))
				.andExpect(jsonPath("$.length()").value(1));
		mockMvc.perform(get("/api/capteurs?recherche=RANG")).andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void completeLUniteEtLaDateDUneObservation() throws Exception {
		Long id = capteur(TypeCapteur.STATION_ET0, 4, "Station");

		envoyer("{\"capteurId\":%d,\"valeur\":5.0}".formatted(id)).andExpect(status().isCreated())
				.andExpect(jsonPath("$.unite").value("mm/jour"))
				.andExpect(jsonPath("$.date").isNotEmpty())
				.andExpect(jsonPath("$.typeCapteur").value("STATION_ET0"))
				.andExpect(jsonPath("$.parcelleId").value(4));
	}

	@Test
	void refuseUneObservationIncoherente() throws Exception {
		Long id = capteur(TypeCapteur.HUMIDITE_SOL, 1, "Rang 1");

		envoyer("{\"capteurId\":%d,\"valeur\":150}".formatted(id)).andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(containsString("hors limites")));
		envoyer("{\"capteurId\":%d,\"valeur\":15,\"unite\":\"mm\"}".formatted(id)).andExpect(status().isBadRequest());
		envoyer("{\"capteurId\":%d,\"valeur\":15,\"date\":\"%s\"}".formatted(id,
				Instant.now().plus(Duration.ofDays(1)))).andExpect(status().isBadRequest());
		envoyer("{\"capteurId\":999999,\"valeur\":15}").andExpect(status().isNotFound());
	}

	@Test
	void protegeUnCapteurQuiADesObservations() throws Exception {
		Long id = capteur(TypeCapteur.PLUVIOMETRE, 1, "Entree");
		observer(id, 5, Instant.now());

		mockMvc.perform(delete("/api/capteurs/" + id)).andExpect(status().isConflict());
		mockMvc.perform(put("/api/capteurs/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"HUMIDITE_SOL\",\"parcelleId\":1,\"localisation\":\"Entree\"}"))
				.andExpect(status().isConflict());
		mockMvc.perform(put("/api/capteurs/" + id).contentType(MediaType.APPLICATION_JSON)
				.content("{\"type\":\"PLUVIOMETRE\",\"parcelleId\":1,\"localisation\":\"Portail\"}"))
				.andExpect(status().isOk());
	}

	@Test
	void filtreEtPagineLHistorique() throws Exception {
		Instant maintenant = Instant.now();
		Long pluie = capteur(TypeCapteur.PLUVIOMETRE, 1, "Entree");
		Long sol = capteur(TypeCapteur.HUMIDITE_SOL, 2, "Rang 1");
		observer(pluie, 5, maintenant.minus(Duration.ofDays(10)));
		observer(pluie, 7, maintenant.minus(Duration.ofDays(1)));
		observer(sol, 16, maintenant.minus(Duration.ofDays(2)));

		mockMvc.perform(get("/api/observations?size=2")).andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.page.totalElements").value(3))
				.andExpect(jsonPath("$.content[0].valeur").value(7.0));
		mockMvc.perform(get("/api/observations?capteurId=" + sol))
				.andExpect(jsonPath("$.page.totalElements").value(1));
		mockMvc.perform(get("/api/observations").param("parcelleId", "1")
				.param("debut", maintenant.minus(Duration.ofDays(3)).toString()).param("fin", maintenant.toString()))
				.andExpect(jsonPath("$.page.totalElements").value(1));
		mockMvc.perform(get("/api/observations?size=0")).andExpect(status().isBadRequest());
	}

	@Test
	void renvoieLesDernieresObservationsDUneParcelle() throws Exception {
		Instant maintenant = Instant.now();
		Long pluie = capteur(TypeCapteur.PLUVIOMETRE, 1, "Entree");
		observer(pluie, 5, maintenant.minus(Duration.ofDays(10)));
		observer(pluie, 7, maintenant.minus(Duration.ofDays(1)));

		mockMvc.perform(get("/api/observations/dernieres?parcelleId=1"))
				.andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].valeur").value(7.0));
		mockMvc.perform(get("/api/observations/dernieres?parcelleId=1&jours=15"))
				.andExpect(jsonPath("$.length()").value(2));
	}

}
