# 002: Datamodell och append-only-loggar

## Sammanhang
Ändringsloggen och åtkomstloggen ska gå att lita på, och en skada får aldrig betalas ut två gånger.

## Val
- `claim_event` och `access_log` har triggers som avvisar `UPDATE`, `DELETE` och `TRUNCATE`.
- Högst en utbetalning som inte har misslyckats får finnas per beslut (partiellt unikt index),
  utöver den unika idempotensnyckeln.
- Försäkringsbelopp per skadetyp ligger i tabellen `policy_coverage`.
- Kundkonton pekar på `customer`. Handläggare och managers har en referens (`HND-001`).

Utöver projektbeskrivningens översikt finns: `claim.claimed_amount`, `claim.info_due_at`, `claim.version`,
`decision.proposed_amount`, `decision.deviation_reason`, `payout.created_at`, `payout.approved_by`
och `payout.approved_at`. `claim.created_at` räknas som anmälningstidpunkt.

## Konsekvenser
- Databasens ägare kan stänga av triggers. Skyddet gäller applikationen, inte en administratör.
  En separat databasroll utan de rättigheterna vore nästa steg.
- Eftersom loggraderna inte kan ändras får `claim_event.note` inte innehålla personuppgifter,
  annars går de inte att anonymisera. Det måste hanteras i M3 och M5.
