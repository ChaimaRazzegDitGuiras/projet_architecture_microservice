package tn.itbs.irrigation.configserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;

/**
 * Le profil "native" lit des fichiers locaux : les tests ne dependent ni du reseau ni de GitHub.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT,
		properties = "spring.cloud.config.server.native.search-locations=classpath:/depot-test")
@ActiveProfiles("native")
class ConfigServerApplicationTests {

	@LocalServerPort
	private int port;

	private String lire(String chemin) {
		return RestClient.create("http://localhost:" + port).get().uri(chemin).retrieve().body(String.class);
	}

	@Test
	void sertLaConfigurationParDefaut() {
		assertThat(lire("/collecte-service-default.properties"))
				.contains("exemple.message: configuration par defaut");
	}

	@Test
	void leProfilRemplaceLaValeurParDefautEtGardeLesAutres() {
		assertThat(lire("/collecte-service-docker.properties"))
				.contains("exemple.message: configuration docker")
				.contains("exemple.commune: valeur commune");
	}

}
