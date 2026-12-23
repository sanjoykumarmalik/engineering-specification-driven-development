# OrderFlow

## What this is

A storefront accepts a basket for one authenticated buyer and reserves every requested line together. Buyers must never be told a partial basket is complete.

## Core value

An accepted purchase preserves inventory accounting. A refused purchase leaves no new work behind.

## Requirements

### Active

- [ ] Reserve a validated cart, look up a known order as its owner and retain one creation record.
- [ ] Demonstrate refusal, contention and rollback on PostgreSQL. Rehearse the decision to withhold public traffic.

### Out of scope

Pricing, list queries, payment, cancellation, expiry, replay safety, event delivery, OpenAPI publication and real customer traffic require later decisions. A repeated POST can buy twice.

## Constraints

Java 21, Maven, Spring Boot 3.5.7, PostgreSQL 16, Flyway and a single issuer. Run on disposable stock only. Work from the approved teaching build. Record any live deviation separately.
