# Lingonris Claims

Ett övningsprojekt: ett REST-API för skadeanmälningar hos det **påhittade** försäkringsbolaget Lingonris Försäkring AB.
All data är fiktiv och ingen verklig organisation avses. Krav och domän beskrivs i [PROJECT_BRIEF.md](PROJECT_BRIEF.md).

**Status:** milstolpe M1 (grund). Projektet har databasschema, hälsokontroll och OpenAPI, men ännu ingen
inloggning och inga ärendefunktioner.

## Förutsättningar

- JDK 21
- Docker (för PostgreSQL och för integrationstesterna)

## Köra lokalt

```bash
cp .env.example .env        # välj ett eget lösenord i .env
docker compose up -d --wait
./mvnw spring-boot:run
```

- Hälsokontroll: <http://localhost:8080/actuator/health>
- Swagger UI: <http://localhost:8080/swagger-ui/index.html>

Har du flera JDK:er på macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.

## Testa

```bash
./mvnw verify
```

Integrationstesterna (`*IT`) startar en egen PostgreSQL med Testcontainers.

## Beslut

De större valen dokumenteras i [docs/decisions](docs/decisions).
