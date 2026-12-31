package se.example.lingonris.claims.policy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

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
class PolicyAccessIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long greta;
    private long astrid;
    private long gretaPolicy;
    private long nilsPolicy;

    @BeforeEach
    void insertFictitiousData() {
        long gretaCustomer = customer("KND-000101", "Greta Lind");
        long nilsCustomer = customer("KND-000102", "Nils Bergkvist");
        greta = id("""
				INSERT INTO user_account (username, password_hash, role, customer_id)
				VALUES ('greta', 'x', 'CUSTOMER', ?) RETURNING id""", gretaCustomer);
        astrid = id("""
				INSERT INTO user_account (username, password_hash, role, handler_reference)
				VALUES ('astrid', 'x', 'HANDLER', 'HND-002') RETURNING id""");
        gretaPolicy = policy("POL-1", gretaCustomer);
        nilsPolicy = policy("POL-2", nilsCustomer);
        jdbc.update("INSERT INTO policy_coverage (policy_id, damage_type, insured_amount) "
                + "VALUES (?, 'WATER_DAMAGE', 100000)", gretaPolicy);
    }

    @Test
    void customerSeesOwnPolicyWithCoverage() {
        assertThat(get("/api/v1/policies", greta, "CUSTOMER"))
                .bodyJson().extractingPath("$[*].policyNumber").asArray()
                .containsExactly("POL-1");
        assertThat(get("/api/v1/policies/" + gretaPolicy, greta, "CUSTOMER"))
                .bodyJson().extractingPath("$.coverages[0].damageType").isEqualTo("WATER_DAMAGE");
    }

    @Test
    void anotherCustomersPolicyIsNotFound() {
        assertThat(get("/api/v1/policies/" + nilsPolicy, greta, "CUSTOMER"))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void handlerIsForbidden() {
        assertThat(get("/api/v1/policies", astrid, "HANDLER"))
                .hasStatus(HttpStatus.FORBIDDEN)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    private MvcTestResult get(String uri, long userId, String role) {
        return mvc.get().uri(uri)
                .with(jwt().jwt(token -> token.subject(String.valueOf(userId)).claim("role", role)))
                .exchange();
    }

    private long customer(String reference, String name) {
        return id("INSERT INTO customer (customer_reference, full_name, email) "
                + "VALUES (?, ?, 'demo@example.com') RETURNING id", reference, name);
    }

    private long policy(String number, long customerId) {
        return id("INSERT INTO policy (policy_number, customer_id, valid_from, valid_to) "
                + "VALUES (?, ?, DATE '2026-01-01', DATE '2026-12-31') RETURNING id", number, customerId);
    }

    private long id(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

}