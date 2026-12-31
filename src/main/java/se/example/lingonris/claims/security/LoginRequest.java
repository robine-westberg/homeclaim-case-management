package se.example.lingonris.claims.security;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record LoginRequest(
        @NotBlank @Size(max = 100) String username,
        @NotBlank @Size(max = 72) String password) {

    // The default record toString would expose the password in logs.
    @Override
    public String toString() {
        return "LoginRequest[redacted]";
    }

}