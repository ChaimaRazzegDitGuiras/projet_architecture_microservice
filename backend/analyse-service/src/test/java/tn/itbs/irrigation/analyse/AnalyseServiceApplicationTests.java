package tn.itbs.irrigation.analyse;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import feign.FeignException;
import tn.itbs.irrigation.analyse.dtos.ObservationDto;
import tn.itbs.irrigation.analyse.dtos.ParcelleDto;
import tn.itbs.irrigation.analyse.feign.CollecteFeign;
import tn.itbs.irrigation.analyse.services.ParcelleService;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AnalyseServiceApplicationTests {

	@Autowired
	private MockMvc mockMvc;
	@Autowired
	private ParcelleService parcelleService;
	@MockitoBean
	private CollecteFeign collecteFeign;

	private Long parcelleId;

	@BeforeEach
	void creerUneOliveraie() {
		parcelleId = parcelleService
				.ajouter(new ParcelleDto(null, "Oliveraie", 2.0, null, null, null, null, null, null)).id();
	}

	private ObservationDto mesure(long capteurId, String type, double valeur, int heures) {
		return new ObservationDto(null, capteurId, valeur, null, Instant.now().minus(Duration.ofHours(heures)), type,
				parcelleId);
	}

	private void collecteRenvoie(ObservationDto... observations) {
		when(collecteFeign.dernieres(parcelleId, 7)).thenReturn(List.of(observations));
	}

	private ResultActions envoyer(String chemin, String json) throws Exception {
		return mockMvc.perform(post(chemin).contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private ResultActions generer(String version) throws Exception {
		return envoyer("/api/recommandations",
				"{\"parcelleId\":%d,\"versionModele\":\"%s\"}".formatted(parcelleId, version));
	}

	@Test
	void genereEtConserveUneRecommandation() throws Exception {
		collecteRenvoie(mesure(1, "STATION_ET0", 5, 1), mesure(2, "PLUVIOMETRE", 5, 1), mesure(3, "HUMIDITE_SOL", 16, 2));

		generer("v2").andExpect(status().isCreated()).andExpect(jsonPath("$.quantiteEau").value(242.2))
				.andExpect(jsonPath("$.versionModele").value("v2"))
				.andExpect(jsonPath("$.fiabilite").value("NORMALE"))
				.andExpect(jsonPath("$.parametresUtilises").value(containsString("Kc=0.7")));

		mockMvc.perform(get("/api/recommandations?parcelleId=" + parcelleId))
				.andExpect(jsonPath("$.page.totalElements").value(1));
		mockMvc.perform(delete("/api/parcelles/" + parcelleId)).andExpect(status().isConflict());
	}

	@Test
	void signaleLesMesuresAnciennes() throws Exception {
		collecteRenvoie(mesure(1, "STATION_ET0", 5, 1), mesure(3, "HUMIDITE_SOL", 16, 72));

		generer("v2").andExpect(jsonPath("$.fiabilite").value("DEGRADEE"))
				.andExpect(jsonPath("$.justification").value(containsString("fiabilité dégradée")));
		// v1 n'utilise pas l'humidite du sol : elle n'est pas concernee
		generer("v1").andExpect(jsonPath("$.fiabilite").value("NORMALE"));
	}

	@Test
	void compareLesModelesMemeSiLUnEstImpossible() throws Exception {
		collecteRenvoie(mesure(1, "STATION_ET0", 5, 1));

		mockMvc.perform(get("/api/recommandations/comparaison?parcelleId=" + parcelleId)).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].quantiteEau").value(544.4))
				.andExpect(jsonPath("$[1].quantiteEau").isEmpty())
				.andExpect(jsonPath("$[1].message").value(containsString("humidité du sol")));
		mockMvc.perform(get("/api/recommandations")).andExpect(jsonPath("$.page.totalElements").value(0));
	}

	@Test
	void expliquePourquoiLeCalculEstImpossible() throws Exception {
		collecteRenvoie();

		generer("v1").andExpect(status().is(422)).andExpect(jsonPath("$.detail").value(containsString("ET0")));
		generer("v9").andExpect(status().isBadRequest());
		envoyer("/api/recommandations", "{\"parcelleId\":999999}").andExpect(status().isNotFound());
	}

	@Test
	void previentQuandCollecteEstIndisponible() throws Exception {
		when(collecteFeign.dernieres(anyLong(), anyInt())).thenThrow(mock(FeignException.class));

		generer("v1").andExpect(status().isServiceUnavailable())
				.andExpect(jsonPath("$.detail").value(containsString("Collecte")));
	}

	@Test
	void appliqueLesParametresParDefautEtControleLesParcelles() throws Exception {
		envoyer("/api/parcelles", "{\"nom\":\"Sfax\",\"surface\":3}").andExpect(status().isCreated())
				.andExpect(jsonPath("$.kc").value(0.7)).andExpect(jsonPath("$.efficience").value(0.9));
		envoyer("/api/parcelles", "{\"nom\":\"Sfax\",\"surface\":-1}").andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.detail").value(containsString("surface")));
		envoyer("/api/parcelles", "{\"nom\":\"Sfax\",\"surface\":3,\"capaciteChamp\":10}")
				.andExpect(status().isBadRequest());
	}

	@Test
	void enregistreLesDeuxVersionsDeModele() throws Exception {
		mockMvc.perform(get("/api/modeles")).andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].version").value("v1")).andExpect(jsonPath("$[1].version").value("v2"));
	}

}
