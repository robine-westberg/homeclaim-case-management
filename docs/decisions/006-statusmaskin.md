# 006: Statusmaskin

## Sammanhang
Projektbeskrivningen anger vilka statusövergångar som är tillåtna. Alla andra ska avvisas.

## Val
- `ClaimStatusMachine` innehåller alla övergångar. Vem som får göra dem, och när, avgörs i servicelagret.
- Avsteg från beskrivningen: `PAID` → `RECONSIDERATION_REQUESTED` är tillåten inom omprövningstiden.
  Annars försvinner möjligheten att få ett delvis beviljat beslut omprövat så fort pengarna betalats ut.
- Otillåten övergång ger 409.

## Konsekvenser
- En omprövning efter utbetalning kan leda till en tilläggsutbetalning. Det hanteras i M4.
- Tiden för omprövning kontrolleras i servicelagret, inte i statusmaskinen.