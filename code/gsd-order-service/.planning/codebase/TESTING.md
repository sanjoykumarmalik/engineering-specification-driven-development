# Verification

MoneyTest checks arithmetic. OrderControllerTest isolates validation. OrderRepositoryTest flushes and clears with PostgreSQL. OrderApiTest exercises full context behavior, injected failures and HTTP transport. Use a separate disposable database for scripts/uat.ps1. Compare Surefire XML with method names before recording success.
