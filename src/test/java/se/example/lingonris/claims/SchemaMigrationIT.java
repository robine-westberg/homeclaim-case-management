package se.example.lingonris.claims;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Verifies the database constraints. Each test is rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class SchemaMigrationIT {

	@Autowired
	private JdbcTemplate jdbc;

	private long userId;
	private long claimId;
	private long decisionId;

	@BeforeEach
	void insertFictitiousClaim() {
		long customerId = insert("""
				INSERT INTO customer (customer_reference, full_name, email)
				VALUES ('KND-000101', 'Greta Lind', 'greta@example.com') RETURNING id""");
		userId = insert("""
				INSERT INTO user_account (username, password_hash, role, handler_reference)
				VALUES ('astrid', 'not-a-real-hash', 'HANDLER', 'HND-002') RETURNING id""");
		long policyId = insert("""
				INSERT INTO policy (policy_number, customer_id, valid_from, valid_to)
				VALUES ('POL-1', ?, DATE '2026-01-01', DATE '2026-12-31') RETURNING id""", customerId);
		claimId = insertClaim("LF-2026-000001", policyId);
		decisionId = insert("""
				INSERT INTO decision (claim_id, outcome, amount, reasoning, decided_by)
				VALUES (?, 'APPROVED', 1000, 'Covered', ?) RETURNING id""", claimId, userId);
		jdbc.update("""
				INSERT INTO claim_event (claim_id, actor_type, actor_user_id, event_type)
				VALUES (?, 'USER', ?, 'CREATED')""", claimId, userId);
		jdbc.update("INSERT INTO access_log (user_id, resource, action) VALUES (?, 'claim/1', 'READ')", userId);
	}

	@Test
	void allTablesAreCreated() {
		assertThat(jdbc.queryForList(
				"SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'", String.class))
				.contains("user_account", "customer", "policy", "policy_coverage", "claim", "claim_event",
						"document", "decision", "payout", "access_log");
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"UPDATE claim_event SET note = 'changed'",
			"DELETE FROM claim_event",
			"TRUNCATE claim_event",
			"UPDATE access_log SET action = 'changed'",
			"DELETE FROM access_log",
			"TRUNCATE access_log" })
	void logTablesAreAppendOnly(String statement) {
		assertThatThrownBy(() -> jdbc.execute(statement)).hasMessageContaining("is append-only");
	}

	@Test
	void idempotencyKeyIsUnique() {
		insertPayout("key-1", "FAILED");

		assertThatThrownBy(() -> insertPayout("key-1", "PENDING"))
				.hasMessageContaining("payout_idempotency_key_key");
	}

	@Test
	void decisionCannotBePaidTwiceWithDifferentKeys() {
		insertPayout("key-1", "COMPLETED");

		assertThatThrownBy(() -> insertPayout("key-2", "PENDING"))
				.hasMessageContaining("payout_one_live_per_decision");
	}

	@Test
	void failedPayoutCanBeRetried() {
		insertPayout("key-1", "FAILED");
		insertPayout("key-2", "COMPLETED");

		assertThat(jdbc.queryForObject("SELECT count(*) FROM payout", Integer.class)).isEqualTo(2);
	}

	@Test
	void diaryNumberIsUnique() {
		long policyId = insert("SELECT policy_id FROM claim WHERE id = ?", claimId);

		assertThatThrownBy(() -> insertClaim("LF-2026-000001", policyId))
				.hasMessageContaining("claim_diary_number_key");
	}

	@Test
	void diaryNumberSequenceIncreases() {
		long first = insert("SELECT nextval('claim_diary_number_seq')");

		assertThat(insert("SELECT nextval('claim_diary_number_seq')")).isEqualTo(first + 1);
	}

	private long insertClaim(String diaryNumber, long policyId) {
		return insert("""
				INSERT INTO claim (diary_number, policy_id, damage_type, damage_date, description,
				                   claimed_amount, status)
				VALUES (?, ?, 'WATER_DAMAGE', DATE '2026-03-01', 'Leak in bathroom', 1000, 'RECEIVED')
				RETURNING id""", diaryNumber, policyId);
	}

	private void insertPayout(String key, String status) {
		jdbc.update("INSERT INTO payout (decision_id, amount, idempotency_key, status) VALUES (?, 1000, ?, ?)",
				decisionId, key, status);
	}

	private long insert(String sql, Object... args) {
		return jdbc.queryForObject(sql, Long.class, args);
	}

}
