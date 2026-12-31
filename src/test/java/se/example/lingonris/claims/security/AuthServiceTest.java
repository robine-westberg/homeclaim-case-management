package se.example.lingonris.claims.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AuthServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final UserAccountRepository accounts = mock(UserAccountRepository.class);
    private final JwtService jwtService = mock(JwtService.class);
    private final AuthService service = new AuthService(accounts, encoder, jwtService,
            new JwtProperties("a-test-secret-that-is-long-enough-0001", Duration.ofMinutes(60)));

    private final UserAccount astrid =
            new UserAccount("astrid", encoder.encode("correct"), Role.HANDLER, null, "HND-002");

    @Test
    void correctPasswordGivesToken() {
        when(accounts.findByUsername("astrid")).thenReturn(Optional.of(astrid));
        when(jwtService.issue(astrid)).thenReturn("token");

        var response = service.login(new LoginRequest("astrid", "correct"));

        assertThat(response).isEqualTo(new TokenResponse("token", "Bearer", 3600));
    }

    @Test
    void wrongPasswordIsRejected() {
        when(accounts.findByUsername("astrid")).thenReturn(Optional.of(astrid));

        assertThatThrownBy(() -> service.login(new LoginRequest("astrid", "wrong")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void unknownUserIsRejected() {
        when(accounts.findByUsername("nobody")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.login(new LoginRequest("nobody", "correct")))
                .isInstanceOf(BadCredentialsException.class);
    }

}