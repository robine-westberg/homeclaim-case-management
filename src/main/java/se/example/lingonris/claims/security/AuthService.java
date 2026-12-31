package se.example.lingonris.claims.security;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
class AuthService {

    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties properties;
    private final String dummyHash;

    AuthService(UserAccountRepository accounts, PasswordEncoder passwordEncoder, JwtService jwtService,
                JwtProperties properties) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.properties = properties;
        this.dummyHash = passwordEncoder.encode("dummy-password-for-timing");
    }

    TokenResponse login(LoginRequest request) {
        var account = accounts.findByUsername(request.username());
        // Always compare a hash, so response time does not reveal whether the user exists.
        var hash = account.map(UserAccount::getPasswordHash).orElse(dummyHash);
        var matches = passwordEncoder.matches(request.password(), hash);
        if (account.isEmpty() || !matches) {
            throw new BadCredentialsException("Bad credentials");
        }
        return new TokenResponse(jwtService.issue(account.get()), "Bearer", properties.expiry().toSeconds());
    }

}