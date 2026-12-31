package se.example.lingonris.claims.demo;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

class DemoDataSeederTest {

    @Test
    void shortPasswordIsRejected() {
        assertThatThrownBy(() -> new DemoDataSeeder(mock(JdbcTemplate.class), mock(PasswordEncoder.class), ""))
                .isInstanceOf(IllegalStateException.class);
    }

}