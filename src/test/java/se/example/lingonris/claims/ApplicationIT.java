package se.example.lingonris.claims;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ApplicationIT {

	@Autowired
	private MockMvcTester mvc;

	@Test
	void healthEndpointReportsUp() {
		assertThat(mvc.get().uri("/actuator/health"))
				.hasStatusOk()
				.bodyJson().extractingPath("$.status").isEqualTo("UP");
	}

	@Test
	void openApiDescriptionIsPublished() {
		assertThat(mvc.get().uri("/v3/api-docs"))
				.hasStatusOk()
				.bodyJson().extractingPath("$.info.title").isEqualTo("Lingonris Claims API");
	}

	@Test
	void swaggerUiIsServed() {
		assertThat(mvc.get().uri("/swagger-ui/index.html")).hasStatusOk();
	}

	@Test
	void otherActuatorEndpointsAreNotExposed() {
		assertThat(mvc.get().uri("/actuator/env").with(jwt())).hasStatus(404);
	}

	@Test
	void apiRequiresAuthentication() {
		assertThat(mvc.get().uri("/api/v1/claims")).hasStatus(401);
	}

}
