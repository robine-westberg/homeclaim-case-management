# Lingonris Claims: projektbeskrivning

## Syfte

Visa att jag kan bygga ett realistiskt backendsystem i Java och Spring Boot för ett område där spårbarhet, roller och tydliga regler är avgörande: skadeanmälningar hos ett försäkringsbolag, hanterade med myndighetsliknande handläggning (diarienummer, beslut med motivering, omprövning, ändringslogg, GDPR).

Bolaget **Lingonris Försäkring AB** och allt data är påhittat. Ingen verklig organisation avses.

## Omfattning

**Ingår:** hemförsäkring, skadeanmälan, handläggning, beslut, omprövning, utbetalning mot en mockad betaltjänst, roller, ändringslogg, åtkomstlogg, GDPR-radering/anonymisering.

**Ingår inte:** riktig inloggning mot BankID, riktiga betalningar, premiehantering, en avancerad frontend (Swagger UI räcker; en liten React-sida är ett tillval sist), mobilapp.

## Roller

| Roll | Får |
|---|---|
| `CUSTOMER` | Se sina egna avtal och ärenden, anmäla skada, komplettera, begära omprövning, se beslut |
| `HANDLER` | Se och handlägga ärenden som tilldelats dem, begära komplettering, fatta beslut upp till gränsbeloppet |
| `MANAGER` | Se alla ärenden, tilldela och omfördela, fatta beslut över gränsbeloppet, godkänna utbetalningar över gränsbeloppet (fyrögonprincip) |

Gränsbelopp för handläggare: 50 000 SEK (konfigurerbart).

## Ärendeflöde och statusövergångar

Statusar: `RECEIVED`, `UNDER_REVIEW`, `AWAITING_INFO`, `DECIDED_APPROVED`, `DECIDED_PARTIAL`, `DECIDED_REJECTED`, `RECONSIDERATION_REQUESTED`, `PAID`, `CLOSED`, `CLOSED_NO_RESPONSE`, `WITHDRAWN`.

| Från | Till | Villkor |
|---|---|---|
| `RECEIVED` | `UNDER_REVIEW` | En handläggare har tilldelats |
| `UNDER_REVIEW` | `AWAITING_INFO` | Handläggaren anger vad som saknas; frist 14 dagar |
| `AWAITING_INFO` | `UNDER_REVIEW` | Kunden har kompletterat |
| `AWAITING_INFO` | `CLOSED_NO_RESPONSE` | Fristen har gått ut (schemalagt jobb) |
| `UNDER_REVIEW` | `DECIDED_*` | Beslut med motivering, belopp och beslutsfattare |
| `DECIDED_APPROVED` / `DECIDED_PARTIAL` | `PAID` | Utbetalning genomförd |
| `DECIDED_*` | `RECONSIDERATION_REQUESTED` | Kunden begär omprövning inom 3 veckor |
| `PAID` | `RECONSIDERATION_REQUESTED` | Kunden begär omprövning inom 3 veckor från beslutet |
| `RECONSIDERATION_REQUESTED` | `UNDER_REVIEW` | Tilldelas en **annan** handläggare än den som beslutade |
| `DECIDED_REJECTED` / `PAID` | `CLOSED` | Omprövningstiden har gått ut |
| `RECEIVED`, `UNDER_REVIEW`, `AWAITING_INFO` | `WITHDRAWN` | Kunden drar tillbaka anmälan |

Alla andra övergångar ska avvisas med ett tydligt fel. Varje övergång skapar en rad i ändringsloggen.

## Täckningskontroll (försäkringsregler)

En skadeanmälan prövas mot avtalet:

- Avtalet var giltigt på skadedatum.
- Skadetypen omfattas (`WATER_DAMAGE`, `BURGLARY`, `FIRE`, `STORM`, `THEFT_AWAY`, `GLASS`).
- Beloppet begränsas av försäkringsbeloppet per skadetyp och minskas med självrisken (standard 1 500 SEK).
- Skadan anmäls inom 12 månader från skadedatum.

Resultatet blir ett förslag som handläggaren kan följa eller avvika från. Avvikelse kräver motivering.

## Datamodell (översikt)

- `user_account` (id, användarnamn, lösenordshash, roll, kundreferens eller handläggar-id)
- `customer` (id, kundreferens, fiktivt namn, e-post, status)
- `policy` (id, avtalsnummer, customer_id, giltig_från, giltig_till, självrisk, försäkringsbelopp per skadetyp)
- `claim` (id, diarienummer, policy_id, skadetyp, skadedatum, beskrivning, status, handläggare, skapad)
- `claim_event` (id, claim_id, tidpunkt, aktör, händelse, från_status, till_status, anteckning): **append-only**
- `document` (id, claim_id, filnamn, innehållstyp, lagringssökväg, uppladdad_av)
- `decision` (id, claim_id, utfall, belopp, motivering, beslutsfattare, tidpunkt, omprövning_av)
- `payout` (id, decision_id, belopp, idempotensnyckel unik, status, tidpunkt)
- `access_log` (id, tidpunkt, användare, resurs, åtgärd)

Diarienummer: `LF-<år>-<6 siffror>`, till exempel `LF-2026-000123`, genererat från en databassekvens.

## API (översikt, versionerat under `/api/v1`)

- `POST /auth/login` (JWT)
- `GET /policies`, `GET /policies/{id}`
- `POST /claims`, `GET /claims`, `GET /claims/{id}`
- `POST /claims/{id}/documents`
- `POST /claims/{id}/assign` (manager)
- `POST /claims/{id}/request-info`, `POST /claims/{id}/supplement`
- `POST /claims/{id}/decision`
- `POST /claims/{id}/reconsideration`
- `POST /claims/{id}/payout` (kräver `Idempotency-Key`-header)
- `GET /claims/{id}/events` (ändringsloggen)
- `DELETE /customers/{id}/personal-data` (anonymisering)

## Utbetalning

Utbetalning sker mot en mockad betaltjänst bakom ett gränssnitt (`PaymentGateway`). Samma `Idempotency-Key` två gånger ska ge samma resultat och aldrig dubbel utbetalning. Belopp över gränsbeloppet kräver godkännande av en manager som inte själv fattat beslutet.

## GDPR

- Anonymisering ersätter namn och e-post med neutrala värden men bevarar ärendehistoriken.
- Åtkomst till kunduppgifter loggas i `access_log`.
- Personuppgifter skrivs inte i applikationsloggar.

## Milstolpar och acceptanskriterier

**M1: Grund (vecka 1)**
- Maven-projekt, Spring Boot, PostgreSQL via Docker Compose, Flyway-migreringar för hela datamodellen.
- `GET /actuator/health` fungerar, OpenAPI visas i Swagger UI.
- GitHub Actions bygger och kör tester vid push.

**M2: Säkerhet (vecka 1-2)**
- Inloggning med JWT och tre roller.
- En kund ser bara sina egna ärenden. En handläggare ser bara tilldelade ärenden. Otillåtna anrop ger 403/404 och testas.

**M3: Handläggning (vecka 2)**
- Statusmaskinen ovan, med tester för alla tillåtna och otillåtna övergångar.
- Tilldelning, komplettering med frist, schemalagd stängning av ärenden utan svar.
- Ändringsloggen är append-only och visar vem som gjorde vad.

**M3.5: Webbgränssnitt**
- React och TypeScript i `frontend/`: logga in, lista ärenden och öppna ett ärende med händelselogg.
- Tester för de tre vyerna, och ett eget CI-jobb som är grönt.

**M4: Försäkringsdomänen (vecka 2-3)**
- Avtal, täckningskontroll, beslut med motivering, omprövning av annan handläggare.
- Utbetalning med idempotens och fyrögonprincip över gränsbeloppet.

**M5: Kvalitet och leverans (vecka 3-4)**
- Integrationstester med Testcontainers för de viktigaste flödena.
- GDPR-anonymisering och åtkomstlogg.
- README med arkitekturbild, hur man kör projektet och vad som medvetet lämnats utanför. ADR:er för de större valen.
- Tillval: RabbitMQ mellan ärendetjänsten och utbetalningen.

## Fiktiv seed-data (för demo och tester)

Bolag: Lingonris Försäkring AB (påhittat).

| Roll | Namn | Referens |
|---|---|---|
| Manager | Olle Ek | `HND-001` |
| Handläggare | Astrid Holm | `HND-002` |
| Handläggare | Ture Falk | `HND-003` |
| Handläggare | Maja Sandell | `HND-004` |
| Kund | Greta Lind | `KND-000101` |
| Kund | Nils Bergkvist | `KND-000102` |
| Kund | Siv Ahlgren | `KND-000103` |

Exempelärenden: vattenskada i badrum (Greta, delvis beviljad), inbrott i förråd (Nils, kompletterad och beviljad), stormskada på tak (Siv, avslag och begärd omprövning).

Lösenord i seed-data är bara för lokal demo, hashas med BCrypt och får inte återanvändas någonstans.
