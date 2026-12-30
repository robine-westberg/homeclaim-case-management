# 003: Diarienummer

## Sammanhang
Diarienumret har formen `LF-<år>-<6 siffror>` och ska genereras från en databassekvens.
Beskrivningen säger inte om löpnumret börjar om varje år.

## Val (antagande)
En global sekvens, `claim_diary_number_seq`, som **inte** börjar om vid årsskiftet.

## Konsekvenser
- Numren är unika utan årsskifteslogik.
- Luckor kan uppstå när en transaktion rullas tillbaka.
- Sekvensen tar slut efter 999 999 ärenden, vilket räcker för en demo.
