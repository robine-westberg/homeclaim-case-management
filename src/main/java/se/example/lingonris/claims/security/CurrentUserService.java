package se.example.lingonris.claims.security;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    private final UserAccountRepository accounts;

    CurrentUserService(UserAccountRepository accounts) {
        this.accounts = accounts;
    }

    /** Reads the account on every call, so a removed account loses access at once. */
    public CurrentUser resolve(Jwt jwt) {
        return accounts.findById(Long.valueOf(jwt.getSubject()))
                .map(account -> new CurrentUser(account.getId(), account.getRole(), account.getCustomerId()))
                .orElseThrow(() -> new BadCredentialsException("Unknown account"));
    }

}