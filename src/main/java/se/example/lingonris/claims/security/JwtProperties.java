package se.example.lingonris.claims.security;

import java.time.Duration;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("claims.jwt")
record JwtProperties(
        @NotNull @Size(min = 32, message = "JWT_SECRET must be at least 32 characters") String secret,
        @NotNull Duration expiry) {
}