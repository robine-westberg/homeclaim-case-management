package se.example.lingonris.claims.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

class JwtServiceTest {

    private final SecurityConfig config = new SecurityConfig();
    private final JwtProperties properties = properties("a-test-secret-that-is-long-enough-0001");

    @Test
    void tokenContainsUserIdAndRole() {
        var token = issue(Clock.systemUTC());

        var jwt = config.jwtDecoder(properties).decode(token);

        assertThat(jwt.getSubject()).isEqualTo("42");
        assertThat(jwt.getClaimAsString("role")).isEqualTo("HANDLER");
    }

    @Test
    void expiredTokenIsRejected() {
        var token = issue(Clock.offset(Clock.systemUTC(), Duration.ofHours(-2)));

        assertThatThrownBy(() -> config.jwtDecoder(properties).decode(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void tokenSignedWithAnotherSecretIsRejected() {
        var token = issue(Clock.systemUTC());
        var other = properties("a-test-secret-that-is-long-enough-0002");

        assertThatThrownBy(() -> config.jwtDecoder(other).decode(token))
                .isInstanceOf(JwtException.class);
    }

    private String issue(Clock clock) {
        var account = new UserAccount("astrid", "hash", Role.HANDLER, null, "HND-002");
        ReflectionTestUtils.setField(account, "id", 42L);
        return new JwtService(config.jwtEncoder(properties), properties, clock).issue(account);
    }

    private static JwtProperties properties(String secret) {
        return new JwtProperties(secret, Duration.ofMinutes(60));
    }

}