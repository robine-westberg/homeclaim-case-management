# Lingonris Claims

A practice project: a REST API for home insurance claims at the **fictional** insurer Lingonris Försäkring AB.
All data is invented and no real organisation is referred to. Requirements and domain are described in [PROJECT_BRIEF.md](PROJECT_BRIEF.md).

**Status:** milestone M2 (security). JWT login, three roles, and read access to claims and policies.
Claims handling comes in M3.

## Prerequisites

- JDK 21
- Docker (for PostgreSQL and the integration tests)

## Run locally

```bash
cp .env.example .env        # fill in DB_PASSWORD, JWT_SECRET and DEMO_PASSWORD
docker compose up -d --wait
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Health check: <http://localhost:8080/actuator/health>

If you have several JDKs on macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.

### Demo users

The `demo` profile adds invented data to an empty database. All users have the password set in `DEMO_PASSWORD`.

| User | Role | Can see |
|---|---|---|
| `olle` | Manager | all claims |
| `astrid`, `ture` | Claims handler | their assigned claims |
| `maja` | Claims handler | no claims |
| `greta`, `nils`, `siv` | Customer | their own claims and policies |

Log in with `POST /api/v1/auth/login`, click **Authorize** in Swagger UI and paste the `accessToken`.

## Known limitations

- No protection against repeated login attempts.
- Access to customer data is not logged yet.

## Tests

```bash
./mvnw verify
```

The integration tests (`*IT`) start their own PostgreSQL using Testcontainers.

## Decisions

The main design choices are documented in [docs/decisions](docs/decisions).
