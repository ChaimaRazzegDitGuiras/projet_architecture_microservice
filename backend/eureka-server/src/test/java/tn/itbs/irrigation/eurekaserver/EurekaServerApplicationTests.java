package tn.itbs.irrigation.eurekaserver;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class EurekaServerApplicationTests {

	@LocalServerPort
	private int port;

	private RestClient client() {
		return RestClient.create("http://localhost:" + port);
	}

	@Test
	void exposeLeRegistreDesServices() {
		String registre = client().get().uri("/eureka/apps").accept(MediaType.APPLICATION_JSON)
				.retrieve().body(String.class);

		assertThat(registre).contains("\"applications\"");
	}

	@Test
	void enregistreUnServicePuisLeRetrouveParSonNom() {
		String instance = """
				{"instance":{"instanceId":"collecte-service:9090","hostName":"localhost","app":"COLLECTE-SERVICE",
				"ipAddr":"127.0.0.1","vipAddress":"collecte-service","status":"UP","port":{"$":9090,"@enabled":"true"},
				"dataCenterInfo":{"@class":"com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo","name":"MyOwn"}}}""";
		client().post().uri("/eureka/apps/COLLECTE-SERVICE").contentType(MediaType.APPLICATION_JSON)
				.body(instance).retrieve().toBodilessEntity();

		String trouve = client().get().uri("/eureka/apps/COLLECTE-SERVICE").accept(MediaType.APPLICATION_JSON)
				.retrieve().body(String.class);

		assertThat(trouve).contains("collecte-service:9090").contains("\"UP\"");
	}

}
