# 001 · Delivery plan

Use the Java 21 and Boot 3.5.7 teaching build or the Java 25 and Boot 4 adaptation, Maven, MVC, Jakarta Validation, JPA and PostgreSQL 16. One service transaction checks the customer, calculates the receipt, saves the aggregate and maps immutable records. Use the API contract in contracts/orders.json. No exposed entities.

## Constitution check

I–III. Start with negative web cases and total assertions, enforce imports with ArchUnit and review the three operations before implementation. IV–VI. Apply V1, validate schema and inspect structured problems. See research.md for dependency choices. VII–VIII. Use the ops build for health and info, review logs and test malformed requests. Release blocked pending ops verification and access controls.

## Sequencing

Finish T001–T005 before P1. P2 needs stored fixtures and can proceed once P1 saves an order. Compare the reloaded receipt before accepting either story. Review size 101 explicitly. The final repository includes V2, so apply both migrations when running the final classes.
