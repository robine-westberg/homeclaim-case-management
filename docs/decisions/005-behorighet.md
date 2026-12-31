# 005: Behörighet

## Sammanhang
Kunder, handläggare och managers får se olika data.

## Val
- Reglerna ligger i servicelagret och har egna enhetstester.
- Frågorna filtreras på ägare eller tilldelad handläggare redan i databasen.
- Någon annans resurs ger 404, så att det inte syns att den finns. Fel roll ger 403.
- Kontot läses från databasen vid varje anrop.
- Endast kunder kan läsa avtal, eftersom projektbeskrivningen inte ger andra roller den rätten (antagande).

## Konsekvenser
- En extra databasfråga per anrop.
- Handläggare kan behöva läsa avtalet för ett tilldelat ärende vid täckningskontrollen i M4.
  Då behöver regeln utökas.
- Åtkomst till kunduppgifter loggas inte än. Det görs i M5.
