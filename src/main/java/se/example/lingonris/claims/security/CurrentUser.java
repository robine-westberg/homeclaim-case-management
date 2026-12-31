package se.example.lingonris.claims.security;

public record CurrentUser(Long id, Role role, Long customerId) {
}