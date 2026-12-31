package se.example.lingonris.claims.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private UserAccountRepository accounts;

    @Autowired
    private PasswordEncoder encoder;

    @BeforeEach
    void createAccount() {
        accounts.save(new UserAccount("astrid", encoder.encode("correct"), Role.HANDLER, null, "HND-002"));
    }

    @Test
    void issuedTokenIsAccepted() throws Exception {
        var result = login("astrid", "correct");
        assertThat(result).hasStatusOk();
        String token = JsonPath.read(result.getResponse().getContentAsString(), "$.accessToken");

        // 404 and not 401: the token passed, but the endpoint is not exposed.
        assertThat(mvc.get().uri("/actuator/env").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void wrongPasswordGivesProblemDetail() {
        assertThat(login("astrid", "wrong"))
                .hasStatus(HttpStatus.UNAUTHORIZED)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void unknownUserIsRejected() {
        assertThat(login("nobody", "correct")).hasStatus(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void blankInputIsRejected() {
        assertThat(login("", "")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MvcTestResult login(String username, String password) {
        return mvc.post().uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
						{"username": "%s", "password": "%s"}""".formatted(username, password))
                .exchange();
    }

}