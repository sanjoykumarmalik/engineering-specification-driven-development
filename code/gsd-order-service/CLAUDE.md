# Order Service team instructions

Work from the directory containing pom.xml. Start with .planning/STATE.md and the active requirement, context and plan. Confirm the named service. This project has no reservation or stock API. Do not borrow the neighboring OrderFlow contract.

Use JDK 21, Spring Boot 3.5.7 and Maven 3.9.11. Run `mvn clean verify` before handoff or `mvn -Pcontainers clean verify` with approved Docker access. Run as a non-root user. Report skipped, missing and failing tests. Use the requirement ID in each test display name. Record decisions and unexpected changes in the plan summary. Keep credentials, private data, tokens and machine-local paths out of committed evidence.

| Rule | Reason |
| :--- | :--- |
| Constructor injection and final collaborators | Make dependencies visible |
| Records for DTOs and explicit mapping at the boundary | Keep JPA entities out of HTTP signatures |
| Money with BigDecimal and Currency | Never store prices in binary floating point |
| New Flyway files and Hibernate validation | Preserve applied history and avoid ddl-auto=update |
| PostgreSQL in tests | H2 cannot demonstrate PostgreSQL transaction locks |
| ProblemDetail in ApiExceptionHandler | Clients need a consistent error format |
| Domain failures derive from DomainException | Keep HTTP statuses out of state transitions |
| No Lombok, field injection or new RestTemplate clients | Keep constructors visible and review new external calls first |

Packages under com.example.orders are domain, persistence, application, api, api.dto and config. Work on one approved task. Ask before altering a public contract, using an external broker, publishing a PR, editing accepted criteria or changing a locked decision. Keep synthetic prices and identities on loopback.
