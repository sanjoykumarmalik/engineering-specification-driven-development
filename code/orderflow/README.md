# OrderFlow · Part XVII service

Start with the [assembled BMAD workshop](bmad-workshop/README.md) for a single project containing the planning files, native tickets, initial sprint snapshot and failing application. The [coverage guide](COURSE-MAP.md) distinguishes the course roadmap from executable behavior.

Read [Chapter 81](../../book/chapter-81.md) for Spring Initializr and BMAD setup. The starter and completed Maven projects are self-contained. Keep the book folder structure for the later chapter scripts. Each project has its own POM, application, V1 migration and tests. A single statement in [the starter](starter/src/main/java/com/example/orderflow/application/OrderService.java) differs from [the reference](completed/src/main/java/com/example/orderflow/application/OrderService.java).

## Run the reference

Use an ordinary user account, JDK 21, Maven 3.9.11 and PowerShell 7.4 or later. The first build fetches dependencies. Start here, in `code/orderflow`.

```powershell
Push-Location ./completed
try {
    mvn clean verify
    if ($LASTEXITCODE -ne 0) { throw 'Resolve the reference failure before editing the starter' }
} finally { Pop-Location }
```

The reference should report nine passing tests, including one ArchUnit test. The application suite uses real PostgreSQL 16.12 via Zonky, MockMvc and synthetic JWT principals. The PostgreSQL log deliberately contains an outbox constraint failure. Look for the final test result. The temporary server uses local TCP and needs a supported native binary. If your workstation requires containers, use `mvn -Pcontainers clean verify` with Docker configured and a PostgreSQL 16.12 image available. Use one profile consistently across a comparison.

## Establish the defect

```powershell
Push-Location ./starter
try {
    mvn clean verify
    if ($LASTEXITCODE -eq 0) { throw 'Unexpected green starter. Inspect the service and test inventory.' }
    Get-Content ./target/surefire-reports/com.example.orderflow.OrderFlowTest.txt
} finally { Pop-Location }
```

Look for ac2RollsBack, ac3LastUnit and unavailableCatalog. A tool failure or a missing report cannot establish the defect. Make a working copy, repair only the approved service decision and repeat the full run. The stock example does not require a model account. Live BMAD and Claude Code work requires separate setup.

## Scope and configuration

The laboratory exercises POST /orders and owner-scoped GET /orders/{id}. The service accepts 1 to 50 distinct lines in a single transaction. A successful creation writes one pending purchase, its lines and one creation event to a local table. The sample application has no event publisher, payment handler, expiration worker or implemented retry guarantee. The adjacent proposal models are separate programs.

To run the application outside tests provide ORDERFLOW_URL as a PostgreSQL JDBC URL, ORDERFLOW_USER, ORDERFLOW_PASSWORD and ORDERFLOW_ISSUER through an approved environment. Use a fresh private database for training. Supply a valid bearer token from that issuer with audience orderflow and a nonblank subject. The V1 migration creates empty tables. See [Chapter 90](../../book/chapter-90.md) for synthetic stock, the local rehearsal and optional container packaging. Never use customer data or commit credentials.

The book pins versions for a reproducible exercise. Review supported versions and advisories before considering a real deployment.
