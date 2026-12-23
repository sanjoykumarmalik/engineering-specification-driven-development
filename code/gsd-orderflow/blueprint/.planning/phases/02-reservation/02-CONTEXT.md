# Phase 2 · Reservation

<domain>
Authenticated order placement and owner lookup using synthetic stock.
</domain>

<decisions>
- D-01. POST /orders accepts 1–50 distinct SKU lines. Require integer quantities 1–1000 and SKU pattern [A-Z0-9-]{1,32}. Invalid input returns 400.
- D-02. Lock stock with pessimistic writes in ascending SKU order. First missing or inactive SKU gives 422. First shortage gives 409 with sku. Raise a runtime refusal inside OrderService.place.
- D-03. Store purchase, lines, decrements and creation event together. Treat an outbox insertion failure as a failed transaction.
- D-04. Use GET /orders/{id} and the authenticated subject. An absent or foreign UUID gives 404. Successful read returns id and status.
</decisions>

<deferred>
Payment, release, replay, broker transport and production identity integration remain outside this phase. Review red evidence before the one-line repair.
</deferred>
