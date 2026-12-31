# Lingonris Claims

Ett övningsprojekt: ett REST-API för skadeanmälningar hos det **påhittade** försäkringsbolaget Lingonris Försäkring AB.
All data är fiktiv och ingen verklig organisation avses. Krav och domän beskrivs i [PROJECT_BRIEF.md](PROJECT_BRIEF.md).

**Status:** milstolpe M2 (säkerhet). Inloggning med JWT, tre roller och läsning av ärenden och avtal.
Ärendehanteringen kommer i M3.

## Förutsättningar

- JDK 21
- Docker (för PostgreSQL och för integrationstesterna)

## Köra lokalt

```bash
cp .env.example .env        # fyll i DB_PASSWORD, JWT_SECRET och DEMO_PASSWORD
docker compose up -d --wait
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

- Swagger UI: <http://localhost:8080/swagger-ui/index.html>
- Hälsokontroll: <http://localhost:8080/actuator/health>

Har du flera JDK:er på macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.

### Demoanvändare

Profilen `demo` lägger in påhittad data i en tom databas. Alla användare har lösenordet i `DEMO_PASSWORD`.

| Användare | Roll | Ser |
|---|---|---|
| `olle` | Manager | alla ärenden |
| `astrid`, `ture` | Handläggare | sina tilldelade ärenden |
| `maja` | Handläggare | inga ärenden |
| `greta`, `nils`, `siv` | Kund | egna ärenden och avtal |

Logga in med `POST /api/v1/auth/login`, klicka **Authorize** i Swagger UI och klistra in `accessToken`.

## Kända brister

- Ingen spärr mot upprepade inloggningsförsök.
- Åtkomst till kunduppgifter loggas inte än.

## Testa

```bash
./mvnw verify
```

Integrationstesterna (`*IT`) startar en egen PostgreSQL med Testcontainers.

## Beslut

De större valen dokumenteras i [docs/decisions](docs/decisions).
