# Order Service working agreement

Read .specify/memory/constitution.md and the selected feature before editing. Show its directory, affected rules and test names. Ask when the decision changes the business outcome. Work on one requested phase. Never commit, push or mark a failing task complete.

Use com.example.orders.order with api, domain and persistence. Production beans use constructors. Use records for HTTP data, manual mapping inside transactions, UTC Clock, exact BigDecimal amounts and Flyway migrations. Never expose a JPA object or log order contents. Keep the server on loopback.

Default build uses Java 21 and Maven. Run `mvn '-Dtest=OrderServiceTest' test`, then `mvn clean verify`. Select Docker with `mvn -Pcontainers clean verify`. If BUILD-BOOT4.txt exists, use Java 25, Docker and `.\mvnw.cmd -Pops clean verify` instead. Run `pwsh -File scripts/check.ps1` after verification. Compare failures with the approved contract before editing tests.

Use JUnit Jupiter, AssertJ or Jupiter assertions, Mockito at boundaries, a MockMvc slice, a PostgreSQL JPA slice and the application context tests. Include both a successful request and a rejected one for every new endpoint. Record unrun checks explicitly.
