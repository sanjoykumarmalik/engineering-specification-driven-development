## Why

A buyer needs a lamp and its matching shade together. A refusal must leave the lamp available. At the last unit two buyers must not both receive a successful reservation.

## What Changes

- Accept an authenticated basket and return an identifier for the pending purchase.
- Protect all inventory changes with a single transaction. Keep the matching creation record locally.
- Allow the buyer to read a known purchase. Treat an order owned by somebody else as missing.

## Capabilities

### New Capabilities

- `order-placement`: Reserve an entire basket or refuse it, and read the resulting purchase as its owner.

## Impact

New Spring Boot application and PostgreSQL schema. Requires an issuer and a client that treats a lost reply as uncertain. The training project uses synthetic identities. Payment, cancellation, stocking tools, catalog editing, event transport, safe retries and public traffic are excluded.
