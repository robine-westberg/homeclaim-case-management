package se.example.lingonris.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClaimCreationIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long greta;
    private long nils;
    private long astrid;
    private long gretaPolicy;

    @BeforeEach
    void insertFictitiousData() {
        long gretaCustomer = customer("KND-000101", "Greta Lind");
        long nilsCustomer = customer("KND-000102", "Nils Bergkvist");
        greta = account("greta", gretaCustomer);
        nils = account("nils", nilsCustomer);
        astrid = id("""
				INSERT INTO user_account (username, password_hash, role, handler_reference)
				VALUES ('astrid', 'x', 'HANDLER', 'HND-002') RETURNING id""");
        gretaPolicy = id("""
				INSERT INTO policy (policy_number, customer_id, valid_from, valid_to)
				VALUES ('POL-1', ?, DATE '2026-01-01', DATE '2027-12-31') RETURNING id""", gretaCustomer);
    }

    @Test
    void customerReportsClaimAndSeesItInTheLog() throws Exception {
        var created = create(greta, "CUSTOMER", "2026-01-15");

        assertThat(created).hasStatus(HttpStatus.CREATED)
                .bodyJson().extractingPath("$.diaryNumber").asString().matches("LF-\\d{4}-\\d{6}");
        assertThat(events(claimId(created), greta, "CUSTOMER"))
                .bodyJson().extractingPath("$[*].actor").asArray().containsExactly("CUSTOMER");
    }

    @Test
    void anotherCustomersPolicyCannotBeUsed() {
        assertThat(create(nils, "CUSTOMER", "2026-01-15")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void handlerCannotReportClaims() {
        assertThat(create(astrid, "HANDLER", "2026-01-15")).hasStatus(HttpStatus.FORBIDDEN);
    }

    @Test
    void damageDateInTheFutureIsRejected() {
        assertThat(create(greta, "CUSTOMER", "2099-01-01")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void anotherCustomersLogIsNotFound() throws Exception {
        var created = create(greta, "CUSTOMER", "2026-01-15");

        assertThat(events(claimId(created), nils, "CUSTOMER")).hasStatus(HttpStatus.NOT_FOUND);
    }

    private MvcTestResult create(long userId, String role, String damageDate) {
        return mvc.post().uri("/api/v1/claims")
                .with(jwt().jwt(token -> token.subject(String.valueOf(userId)).claim("role", role)))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
						{"policyId": %d, "damageType": "GLASS", "damageDate": "%s",
						 "description": "Broken window", "claimedAmount": 3000}"""
                        .formatted(gretaPolicy, damageDate))
                .exchange();
    }

    private MvcTestResult events(int claimId, long userId, String role) {
        return mvc.get().uri("/api/v1/claims/" + claimId + "/events")
                .with(jwt().jwt(token -> token.subject(String.valueOf(userId)).claim("role", role)))
                .exchange();
    }

    private static int claimId(MvcTestResult result) throws Exception {
        return JsonPath.read(result.getResponse().getContentAsString(), "$.id");
    }

    private long customer(String reference, String name) {
        return id("INSERT INTO customer (customer_reference, full_name, email) "
                + "VALUES (?, ?, 'demo@example.com') RETURNING id", reference, name);
    }

    private long account(String username, long customerId) {
        return id("INSERT INTO user_account (username, password_hash, role, customer_id) "
                + "VALUES (?, 'x', 'CUSTOMER', ?) RETURNING id", username, customerId);
    }

    private long id(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

}