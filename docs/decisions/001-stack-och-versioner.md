# 001: Stack och versioner

## Sammanhang
Projektbeskrivningen angav Spring Boot 3.x. När projektet skapades erbjöd Spring Initializr bara 4.x.

## Val
Java 21, Spring Boot 4.2.1, Maven (wrapper), PostgreSQL 16, Flyway och springdoc-openapi 3.x.
Spring Security läggs till i M2 tillsammans med inloggningen.

## Konsekvenser
- Exempel och guider skrivna för Spring Boot 3 kan behöva anpassas (bland annat nya starter- och testpaket).
- Fram till M2 är API:et oskyddat. Det ska bara köras lokalt.
