# Order Service · Greenfield Spring Boot with GSD

Open this directory in VS Code. This is the course's shop service. The separate OrderFlow exercise in the book covers stock reservation. They have different endpoints, packages, databases and acceptance criteria. Use one empty disposable database per exercise. Never share these synthetic examples with an untrusted network. The project binds to loopback and has no authentication. Customer identifiers and quoted prices are supplied by the test client.

## Start in five minutes

Use JDK 21, Maven 3.9.11 on PATH, Git and PowerShell 7.4+. The course allows a build wrapper. This edition uses the same installed Maven as the other book labs. Run as a non-root user. The first build needs Maven repository access. Tests start temporary PostgreSQL 16.12 processes without a shared database.

```powershell
mvn clean verify
if ($LASTEXITCODE) { throw 'Inspect the first test or build failure' }
Get-ChildItem target/surefire-reports -Filter '*.txt' | Get-Content
```

Expect thirteen tests across four classes in the combined reference. With a working Docker daemon, `mvn -Pcontainers clean verify` selects PostgreSQL Testcontainers instead. To work with an assistant, see [the command reference](docs/COMMANDS.md) and [project instructions](CLAUDE.md). Keep the live session in a fresh repository. Do not run new-project over this completed reference.

## Find the decisions

| Start here | Question |
| :--- | :--- |
| [Interview](docs/PRD.md) and [project](.planning/PROJECT.md) | What should a shopper or operator see? |
| [Requirements](.planning/REQUIREMENTS.md) and [roadmap](.planning/ROADMAP.md) | Which phase and example establish each promise? |
| [Current state](.planning/STATE.md) and [milestones](.planning/MILESTONES.md) | Which checks are still open? |
| [Configuration](.planning/config.json) and [phase files](.planning/phases/) | What can run in parallel? |
| [Codebase](.planning/codebase/) and [legacy exercise](docs/legacy-returns.md) | Which conventions belong to which repository? |
| [OpenAPI](docs/openapi.json) and [HTTP exercise](scripts/uat.ps1) | Can a real client recover a lost response? |

## Directory guide

- `pom.xml`, `CLAUDE.md` and `.gitignore` sit beside `.planning/` and `src/`.
- `.planning/` contains PROJECT.md, REQUIREMENTS.md, ROADMAP.md, STATE.md, config.json, MILESTONES.md and the research, codebase, phases, quick, todos, debug and spikes folders.
- `.planning/phases/01-order-domain/` has numbered CONTEXT, RESEARCH, PLAN, SUMMARY, VERIFICATION and UAT files. Phases 2–7 use the same format. They are authored study records, independent of any live session.
- `src/main/java/com/example/orders/` contains OrdersApplication and the following packages.
  - `domain/` contains Order, OrderLine, Money, OrderStatus and domain exceptions.
  - `persistence/` contains the customer-scoped OrderRepository.
  - `application/` contains OrderService and OutboxRelay.
  - `api/` contains OrderController, ApiExceptionHandler and `dto/` for CreateOrder and Receipt.
  - `config/` contains the clock and the optional Kafka scheduler.
- `src/main/resources/` contains application.properties and four versioned Flyway migrations in `db/migration/`.
- `src/test/java/com/example/orders/` contains domain, MVC, JPA and full-context tests plus TestDatabase.
- `docs/` holds the interview, command guide, legacy case, API contract and the two-milestone source patch.
- `scripts/` contains the phase validator and the HTTP client. A local Claude Code installation creates additional files in its own live repository.

## Reproduce both milestones

In a fresh disposable copy, run the following once from this service root. The patch changes Maven and Java sources, tests and migrations. It leaves the full reference planning folder in place for comparison. It never downgrades a database. Use a new database for v1.0. Do not run v1.0 against an existing v1.1 schema.

```powershell
git init
if ($LASTEXITCODE) { throw 'Check Git' }
git apply --check -R docs/v1.1.patch
if ($LASTEXITCODE) { throw 'Use a pristine workshop' }
git apply -R docs/v1.1.patch
if ($LASTEXITCODE) { throw 'Baseline extraction failed' }
mvn clean verify
if ($LASTEXITCODE) { throw 'Review v1.0' }
```

At v1.0 expect nine tests. To rehearse an upgrade, run the JAR with a disposable database using the instructions below. Place a sample order and preserve the receipt. Stop the process before refreshing the sources.

```powershell
git apply --check docs/v1.1.patch
if ($LASTEXITCODE) { throw 'Review local edits' }
git apply docs/v1.1.patch
if ($LASTEXITCODE) { throw 'Upgrade failed' }
mvn clean verify
if ($LASTEXITCODE) { throw 'Review v1.1' }
```

Restart using the same database. Expect Flyway to add V3 and V4. Retrieve the old UUID and compare it with the recorded receipt. The outbox covers new orders only. No historical events are fabricated.

## Local HTTP run

Supply DB_URL, DB_USER and DB_PASSWORD in the environment for a dedicated PostgreSQL database whose role can run migrations. Never commit those values. Run `java -jar target/orders-1.0.0.jar`. The Maven artifact version stays constant across the teaching milestones. In a second PowerShell window use this example against either version.

```powershell
$root = 'http://127.0.0.1:8080/api/orders'
$request = '{"customerId":"11111111-1111-4111-8111-111111111111","lines":[{"sku":"SKU-1","quantity":2,"unitPrice":"9.99","currency":"EUR"}]}'
$receipt = Invoke-RestMethod -Uri $root -Method Post -ContentType application/json -Body $request
$receipt
Invoke-RestMethod "$root/$($receipt.id)"
```

On the second milestone also run `pwsh -NoProfile -File ./scripts/uat.ps1`. It creates synthetic records. Expect the original PLACED receipt on replay and current CANCELLED state on lookup. Stop the application after use.

## Optional verification

Run `pwsh -NoProfile -File ./scripts/plans.ps1 -Tool /path/to/.claude/gsd-core/bin/gsd-tools.cjs` with the reviewed 1.25.0 helper from a separate installation. Substitute its absolute path. The check expects nine plans across seven phases. A completed summary is a reading aid. Keep the live project free of these summaries until work has actually run.

With dependency access run `mvn -Pdocs spring-boot:run` against the local database and compare `http://127.0.0.1:8080/v3/api-docs` with docs/openapi.json. Check status codes, the Location header and validation examples separately. Automatic generation can omit them.

To test Kafka use an approved disposable broker and a precreated order-placed.v1 topic. In the process environment set SPRING_KAFKA_BOOTSTRAP_SERVERS to the broker and ORDERS_RELAY_ENABLED to true. Use isolated synthetic records only. Start a consumer before creating the order. Compare eventId, orderId and schemaVersion with the outbox. Stop the process and clear these settings after the trial. Delivery can repeat. Consumer deduplication by eventId must be atomic with the consumer's business effect. The default tests simulate a missed acknowledgement and never contact Kafka.
