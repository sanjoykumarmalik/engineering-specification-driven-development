# Order Service · Feature 002 contract delta

POST /orders/{id}/cancel takes a UUID and application/json. A valid body is `{"reason":"duplicate"}`. The reason must be a nonblank string of at most 500 UTF-16 units, excluding U+0000. Use valid Unicode. A successful first cancellation and valid sequential retries return 200 application/json. A receipt can look like this.

```json
{"id":"a0000000-0000-4000-8000-000000000001","customerId":"C1","status":"CANCELLED","lines":[{"sku":"PEN","quantity":2}],"reason":"duplicate","cancelledAt":"2026-12-23T09:10:11.123456Z"}
```

POST /orders still creates PLACED orders. For GET /orders replace the earlier PLACED-only status constraint with PLACED, SHIPPED or CANCELLED. Return reason and cancelledAt only for CANCELLED. The same order fields and line order survive.

Return application/problem+json for a blank reason (400), an absent UUID (404 with detail `Order not found.`) or an already shipped order or conflicting version (409). Resolve a 409 by fetching the customer's list and matching the UUID. A retry following a concurrent win by another cancellation returns the winning receipt.
