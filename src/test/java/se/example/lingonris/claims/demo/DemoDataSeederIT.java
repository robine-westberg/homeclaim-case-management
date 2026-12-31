package se.example.lingonris.claims.demo;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import se.example.lingonris.claims.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "claims.demo.password=demo-test-password")
@AutoConfigureMockMvc
@ActiveProfiles("demo")
class DemoDataSeederIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private DemoDataSeeder seeder;

    @Test
    void customerCanLogInAndSeeOwnClaim() throws Exception {
        assertThat(claimsFor("greta"))
                .bodyJson().extractingPath("$").asArray().hasSize(1);
    }

    @Test
    void handlerWithoutClaimsSeesNothing() throws Exception {
        assertThat(claimsFor("maja"))
                .bodyJson().extractingPath("$").asArray().isEmpty();
    }

    @Test
    void runningAgainAddsNothing() {
        seeder.run(new DefaultApplicationArguments());

        assertThat(jdbc.queryForObject("SELECT count(*) FROM claim", Integer.class)).isEqualTo(3);
    }

    private org.springframework.test.web.servlet.assertj.MvcTestResult claimsFor(String username)
            throws Exception {
        var login = mvc.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
						{"username": "%s", "password": "demo-test-password"}""".formatted(username))
                .exchange();
        String token = JsonPath.read(login.getResponse().getContentAsString(), "$.accessToken");
        return mvc.get().uri("/api/v1/claims")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange();
    }

}