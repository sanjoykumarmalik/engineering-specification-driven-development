# Order Service · Part XX course workshop

A buyer orders two cartons at €10 and one at €5.50. The clerk needs the latest receipt. Support later cancels the extra purchase. This project contains both features, including the decisions, code and checks that connect them.

**Start with the [guided workshop](docs/WORKSHOP.md)** for Windows, VS Code, Claude Code and Spec Kit. The [course map](docs/COURSE-MAP.md) identifies each lesson and exercise. Open this directory as its own workspace. The sibling projects in the full book teach a separate contract.

## Run the completed example

Use JDK 21, Maven 3.9 and PowerShell 7 as an ordinary user. The default tests start a private PostgreSQL 16.12 instance on a supported host. For Docker, run `mvn -Pcontainers clean verify` instead. The [Java 25 and Boot 4 exercise](docs/WORKSHOP.md) uses a generated Maven Wrapper and Docker.

```powershell
mvn clean verify
if ($LASTEXITCODE) { throw 'Build failed' }
pwsh -NoProfile -File scripts/check.ps1
if ($LASTEXITCODE) { throw 'Cancellation evidence failed' }
mvn spring-boot:test-run
```

Keep the terminal running. In another terminal at this root run `pwsh -NoProfile -File scripts/uat.ps1`. Expect the verified order ID. Stop the server with Ctrl+C. This launcher discards the database. For a persistent database use the workshop instructions.

## Where to make a change

| Location | Responsibility |
| :--- | :--- |
| [CLAUDE.md](CLAUDE.md), [.claude](.claude/) | Working agreement, shared permissions and nine installed skills |
| [.specify](.specify/) | Constitution, templates, PowerShell scripts and integration metadata |
| [001](specs/001-create-and-list-orders/) and [002](specs/002-cancel-order/) | Decisions, OpenAPI, plans, tasks, checklists and quickstarts |
| [Application root](src/main/java/com/example/orders/) | Bootstrap and UTC clock |
| [API](src/main/java/com/example/orders/order/api/) | HTTP input, validation, responses and exception mapping |
| [Domain](src/main/java/com/example/orders/order/domain/) | Use cases, business errors and immutable output |
| [Persistence](src/main/java/com/example/orders/order/persistence/) | Order aggregate, lines, customers, status and JPA repositories |
| [Resources](src/main/resources/) | YAML settings, V1 schema and V2 receipt migration |
| [Tests](src/test/java/com/example/orders/) | Architecture, MVC, domain, JPA, full context and development launcher |
| [Automation](scripts/) and [CI](.github/workflows/verify.yml) | Local acceptance, template customization, evidence checks and standalone repository build |

**Local teaching system.** Anyone who can reach this server can read and change synthetic purchases. Caller prices are trusted. There is no authorization, inventory reservation or payment. Use an isolated database. Never expose this service to a network. Review scripts and dependency versions before running them. Generated Spec Kit material is distributed under [its license](SPEC-KIT-LICENSE).

The bundled Spec Kit 1.5.1 files have local Markdown alignment edits in the analyze and converge skills and the plan template. The original integration manifests retain the upstream checksums. Review those formatting differences when refreshing the installation. The template's relative spec link resolves in a generated feature folder.
