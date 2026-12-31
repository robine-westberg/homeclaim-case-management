package se.example.lingonris.claims.demo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Inserts fictitious data for local demos. Only active with the "demo" profile. */
@Component
@Profile("demo")
class DemoDataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private static final Map<String, BigDecimal> COVERAGE = Map.of(
            "WATER_DAMAGE", new BigDecimal("200000"),
            "BURGLARY", new BigDecimal("100000"),
            "FIRE", new BigDecimal("1000000"),
            "STORM", new BigDecimal("150000"),
            "THEFT_AWAY", new BigDecimal("30000"),
            "GLASS", new BigDecimal("20000"));

    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;
    private final String password;

    DemoDataSeeder(JdbcTemplate jdbc, PasswordEncoder passwordEncoder,
                   @Value("${claims.demo.password}") String password) {
        if (password.length() < 8) {
            throw new IllegalStateException("DEMO_PASSWORD must be at least 8 characters");
        }
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (id("SELECT count(*) FROM user_account") > 0) {
            log.info("Users already exist, demo data is not inserted");
            return;
        }
        var hash = passwordEncoder.encode(password);

        long olle = staff("olle", hash, "MANAGER", "HND-001");
        long astrid = staff("astrid", hash, "HANDLER", "HND-002");
        long ture = staff("ture", hash, "HANDLER", "HND-003");
        staff("maja", hash, "HANDLER", "HND-004");

        var greta = customer("greta", hash, "KND-000101", "Greta Lind", "POL-2026-0001");
        var nils = customer("nils", hash, "KND-000102", "Nils Bergkvist", "POL-2026-0002");
        var siv = customer("siv", hash, "KND-000103", "Siv Ahlgren", "POL-2026-0003");

        long water = claim(greta, "WATER_DAMAGE", LocalDate.of(2026, 11, 3),
                "Water leak in the bathroom", 42_000);
        long burglary = claim(nils, "BURGLARY", LocalDate.of(2026, 10, 18),
                "Break-in in the storage room", 18_500);
        claim(siv, "STORM", LocalDate.of(2026, 12, 5), "Storm damage to the roof", 65_000);

        assign(water, astrid, olle);
        assign(burglary, ture, olle);
        log.info("Demo data inserted");
    }

    private long staff(String username, String hash, String role, String reference) {
        return id("""
				INSERT INTO user_account (username, password_hash, role, handler_reference)
				VALUES (?, ?, ?, ?) RETURNING id""", username, hash, role, reference);
    }

    private Customer customer(String username, String hash, String reference, String name,
                              String policyNumber) {
        long customerId = id("""
				INSERT INTO customer (customer_reference, full_name, email)
				VALUES (?, ?, ?) RETURNING id""", reference, name, username + "@example.com");
        long userId = id("""
				INSERT INTO user_account (username, password_hash, role, customer_id)
				VALUES (?, ?, 'CUSTOMER', ?) RETURNING id""", username, hash, customerId);
        long policyId = id("""
				INSERT INTO policy (policy_number, customer_id, valid_from, valid_to)
				VALUES (?, ?, DATE '2026-01-01', DATE '2027-12-31') RETURNING id""", policyNumber, customerId);
        COVERAGE.forEach((type, amount) -> jdbc.update(
                "INSERT INTO policy_coverage (policy_id, damage_type, insured_amount) VALUES (?, ?, ?)",
                policyId, type, amount));
        return new Customer(userId, policyId);
    }

    private long claim(Customer customer, String damageType, LocalDate damageDate, String description,
                       int amount) {
        long claimId = id("""
				INSERT INTO claim (diary_number, policy_id, damage_type, damage_date, description,
				                   claimed_amount, status)
				VALUES ('LF-' || to_char(now(), 'YYYY') || '-'
				        || lpad(nextval('claim_diary_number_seq')::text, 6, '0'),
				        ?, ?, ?, ?, ?, 'RECEIVED') RETURNING id""",
                customer.policyId(), damageType, damageDate, description, amount);
        event(claimId, customer.userId(), "CREATED", null, "RECEIVED");
        return claimId;
    }

    private void assign(long claimId, long handlerId, long managerId) {
        jdbc.update("UPDATE claim SET handler_id = ?, status = 'UNDER_REVIEW' WHERE id = ?", handlerId, claimId);
        event(claimId, managerId, "ASSIGNED", "RECEIVED", "UNDER_REVIEW");
    }

    private void event(long claimId, long actorId, String type, String from, String to) {
        jdbc.update("""
				INSERT INTO claim_event (claim_id, actor_type, actor_user_id, event_type, from_status, to_status)
				VALUES (?, 'USER', ?, ?, ?, ?)""", claimId, actorId, type, from, to);
    }

    private long id(String sql, Object... args) {
        return jdbc.queryForObject(sql, Long.class, args);
    }

    private record Customer(long userId, long policyId) {
    }

}