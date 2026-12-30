package se.example.lingonris.claims.security;

record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}