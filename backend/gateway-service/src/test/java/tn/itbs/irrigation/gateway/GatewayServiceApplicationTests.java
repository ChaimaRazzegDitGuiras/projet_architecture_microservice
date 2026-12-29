package tn.itbs.irrigation.gateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.sun.net.httpserver.HttpServer;

import tn.itbs.irrigation.gateway.filters.TrackingFilter;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class GatewayServiceApplicationTests {

	private static final HttpServer fauxCollecte = demarrerFauxCollecte();

	@LocalServerPort
	private int port;

	/** Faux microservice : il repond avec le chemin et l'identifiant qu'il a recus. */
	private static HttpServer demarrerFauxCollecte() {
		try {
			HttpServer serveur = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
			serveur.createContext("/", echange -> {
				String recu = echange.getRequestURI().getPath() + "|"
						+ echange.getRequestHeaders().getFirst(TrackingFilter.CORRELATION_ID);
				byte[] corps = recu.getBytes(StandardCharsets.UTF_8);
				echange.sendResponseHeaders(200, corps.length);
				echange.getResponseBody().write(corps);
				echange.close();
			});
			serveur.start();
			return serveur;
		} catch (IOException e) {
			throw new IllegalStateException(e);
		}
	}

	@DynamicPropertySource
	static void adresseDuFauxCollecte(DynamicPropertyRegistry registre) {
		registre.add("spring.cloud.discovery.client.simple.instances.collecte-service[0].uri",
				() -> "http://localhost:" + fauxCollecte.getAddress().getPort());
	}

	@AfterAll
	static void arreter() {
		fauxCollecte.stop(0);
	}

	private HttpResponse<String> appeler(String chemin, String... entetes) throws Exception {
		HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create("http://localhost:" + port + chemin));
		if (entetes.length > 0) {
			requete.headers(entetes);
		}
		return HttpClient.newHttpClient().send(requete.build(), BodyHandlers.ofString());
	}

	@Test
	void routeVersLeServiceEnRetirantLePrefixe() throws Exception {
		HttpResponse<String> reponse = appeler("/collecte/api/capteurs");

		assertThat(reponse.statusCode()).isEqualTo(200);
		assertThat(reponse.body()).startsWith("/api/capteurs|");
	}

	@Test
	void genereLeMemeIdentifiantPourLeServiceEtLeClient() throws Exception {
		HttpResponse<String> reponse = appeler("/collecte/api/capteurs");

		String identifiant = reponse.headers().firstValue(TrackingFilter.CORRELATION_ID).orElseThrow();
		assertThat(identifiant).isNotBlank();
		assertThat(reponse.body()).endsWith("|" + identifiant);
	}

	@Test
	void conserveLIdentifiantEnvoyeParLeClient() throws Exception {
		HttpResponse<String> reponse = appeler("/collecte/api/capteurs", TrackingFilter.CORRELATION_ID, "test-123");

		assertThat(reponse.body()).endsWith("|test-123");
		assertThat(reponse.headers().allValues(TrackingFilter.CORRELATION_ID)).containsExactly("test-123");
	}

	@Test
	void refuseUnCheminInconnu() throws Exception {
		assertThat(appeler("/inconnu").statusCode()).isEqualTo(404);
	}

}
