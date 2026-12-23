# Implementation plan · Create and list orders

## Technical context

Java 21 and Spring Boot 3.5.7 with Maven. Use Spring MVC, Bean Validation, Spring Data JPA, Flyway and PostgreSQL. Exercise the application with MockMvc and real PostgreSQL. Run the service only on loopback with synthetic data.

## Constitution Check

| Principle | Before design | After design and review evidence to collect |
| :--- | :--- | :--- |
| I | Require approved examples | Compare [specification](spec.md) with [HTTP contract](contracts/orders.yaml) and both error paths. |
| II | Keep writes atomic | Inspect controller delegation, service transaction and the mixed slip rejection. |
| III | Start from empty storage | Check V1 migration and validation during fresh startup. |
| IV | Put tests before feature code | Record observed failures during development, inspect final test reports and compare names with [tasks](tasks.md). |
| V | Restrict the experiment | Inspect loopback binding and local environment variables. Use synthetic customer references. |

Design review found no requested exception. Runtime evidence remains a separate acceptance step.

## Project structure

Keep the application under `src/main/java/com/example/orders`. The controller handles transport, the service coordinates the transaction and maps results, and the repository handles persistence. Keep collection access within the transaction. Store migrations under `src/main/resources/db/migration`. Tests live in `src/test/java/com/example/orders`.

## Delivery sequence

1. Review [decisions](research.md) and [fields](data-model.md). Resolve any new ambiguity before modifying code.
2. Check [requirements](checklists/requirements.md) and [API review](checklists/api.md) against the contract.
3. Record and reject slips first. Verify the accepted receipt independently.
4. Add listing and exact selection. Reconcile submitted lines after persistence using the [validation guide](quickstart.md).
5. Review SC-001 and SC-002 against observed results. Document any manual checks separately.
