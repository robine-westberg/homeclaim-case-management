package se.example.lingonris.claims.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
class OpenApiConfig {

	@Bean
	OpenAPI claimsOpenApi() {
		return new OpenAPI().info(new Info()
				.title("Lingonris Claims API")
				.description("Claims handling for the fictional insurer Lingonris Försäkring AB")
				.version("v1"));
	}

}
