package se.example.lingonris.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Transactional;
import se.example.lingonris.claims.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClaimAccessIT {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    private long greta;
    private long astrid;
    private long maja;
    private long olle;
    private long gretaClaim;
    private long nilsClaim;

    @BeforeEach
    void insertFictitiousData() {
        long gretaCustomer = customer("KND-000101", "Greta Lind");
        long nilsCustomer = customer("KND-000102", "Nils Bergkvist");

        greta = id("""
				INSERT INTO user_account (username, password_hash, role, customer_id)
				VALUES ('greta', 'x', 'CUSTOMER', ?) RETURNING id""", gretaCustomer);
        astrid = staff("astrid", "HANDLER", "HND-002");
        long ture = staff("ture", "HANDLER", "HND-003");
        maja = staff("maja", "HANDLER", "HND-004");
        olle = staff("olle", "MANAGER", "HND-001");

        gretaClaim = claim("LF-2026-900001", policy("POL-1", gretaCustomer), astrid);
        nilsClaim = claim("LF-2026-900002", policy("POL-2", nilsCustomer), ture);
    }

    @Test
    void customerSeesOnlyOwnClaims() {
        assertThat(get("/api/v1/claims", greta, "CUSTOMER"))
                .bodyJson().extractingPath("$[*].diaryNumber").asArray()
                .containsExactly("LF-2026-900001");
        assertThat(get("/api/v1/claims/" + gretaClaim, greta, "CUSTOMER")).hasStatusOk();
        assertThat(get("/api/v1/claims/" + nilsClaim, greta, "CUSTOMER")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void handlerSeesOnlyAssignedClaims() {
        assertThat(get("/api/v1/claims", astrid, "HANDLER"))
                .bodyJson().extractingPath("$[*].diaryNumber").asArray()
                .containsExactly("LF-2026-900001");
        assertThat(get("/api/v1/claims/" + nilsClaim, astrid, "HANDLER")).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void handlerWithoutAssignmentsGetsEmptyList() {
        assertThat(get("/api/v1/claims", maja, "HANDLER"))
                .bodyJson().extractingPath("$").asArray().isEmpty();
    }

    @Test
    void managerSeesAllClaims() {
        assertThat(get("/api/v1/claims", olle, "MANAGER"))
                .bodyJson().extractingPath("$[*].diaryNumber").asArray()
                .containsExactlyInAnyOrder("LF-2026-900001", "LF-2026-900002");
        assertThat(get("/api/v1/claims/" + nilsClaim, olle, "MANAGER")).hasStatusOk();
    }

    @Test
    void tokenForRemovedAccountIsRejected() {
        assertThat(get("/api/v1/claims", 999_999L, "MANAGER")).hasStatus(HttpStatus.UNAUTHORIZED);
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

    private long staff(String username, String role, String reference) {
        return id("INSERT INTO user_account (username, password_hash, role, handler_reference) "
                + "VALUES (?, 'x', ?, ?) RETURNING id", username, role, reference);
    }

    private long policy(String number, long customerId) {
        return id("INSERT INTO policy (policy_number, customer_id, valid_from, valid_to) "
                + "VALUES (?, ?, DATE '2026-01-01', DATE '2026-12-31') RETURNING id", number, customerId);
    }

    private long claim(String diaryNumber, long policyId, long handlerId) {
        return id("""
				INSERT INTO claim (diary_number, policy_id, damage_type, damage_date, description,
				                   claimed_amount, status, handler_id)
				VALUES (?, ?, 'WATER_DAMAGE', DATE '2026-03-01', 'Leak in bathroom', 1000, 'UNDER_REVIEW', ?)
				RETURNING id""", diaryNumber, policyId, handlerId);
    }

    private long id(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

}