# OrderFlow discovery brief

An authenticated buyer submits a basket to a storefront. A lamp without its matching shade is no use to this buyer. If we cannot supply all requested items, a refused attempt must leave the earlier stock available. The last unit must support only one purchase. A buyer with the identifier should be able to check the result without another buyer seeing it.

Use Java 21, Maven, Spring Boot and an isolated PostgreSQL 16 database with Flyway. Show a durable local creation record for each successful order. Work with synthetic customers. No live sales.

Ask about simultaneous buyers, failing lines, event insertion failure, repeated submissions and the boundary of the first release. Price calculation, listing, payment and cancellation need a separate decision.
