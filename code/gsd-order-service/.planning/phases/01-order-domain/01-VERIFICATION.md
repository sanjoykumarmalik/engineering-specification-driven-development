# Phase 1 · Verification

- mvn "-Dtest=MoneyTest#rounding" test — Half-even ties differ and adding USD to EUR fails.
- mvn "-Dtest=OrderRepositoryTest,MoneyTest" test — The aggregate reloads with A before B and 0 or 51 lines fail.

Rerun the listed checks on your own revision before signing acceptance.
