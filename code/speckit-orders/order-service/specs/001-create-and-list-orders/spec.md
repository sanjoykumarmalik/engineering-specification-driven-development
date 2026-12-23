# 001 · Create and list orders

## User scenarios

P1. A purchasing clerk needs a durable receipt. Given C-100, two SKU-1 at 10.00 and one SKU-2 at 5.50, placing the order returns PLACED, a unique reference and EUR 25.50. The clerk can read it back after leaving the page.

P2. A support representative needs the latest purchase. Given two purchases for C-100 and a newer one for C-200, the first page for C-100 shows only its own purchases in reverse time order. A known customer without orders gets an empty page.

## Requirements

- FR-001 Reject empty orders and orders with more than 50 lines.
- FR-002 Each line needs a SKU, a positive whole quantity and a positive EUR price with at most two decimal places.
- FR-003 Compute the sum of quantity times unit price. Reject amounts above 99999999999999999.99.
- FR-004 Reject unknown customers without creating an order.
- FR-005 Show newest first, default 20 per page. Accept 1 to 100. Break equal timestamps by descending identifier.
- FR-006 Reject repeated SKUs in one order, even at different prices.
- FR-007 Retrieve one purchase by its full reference or report it missing.

## Clarifications

The local customer register contains C-100 and C-200. All amounts are EUR. Page numbers start at zero. Fifty distinct products fit. Combining duplicate lines could hide a price discrepancy, so reject the entire submission. Two separate valid submissions create two orders. Payment, shipping and caller identity are outside this exercise.

## Success criteria

SC-001 targets p95 below 300 ms. Defer the performance claim until a representative load run. SC-002 requires a machine-readable problem on every defined rejection. Sampled tests support the contract without proving exhaustive coverage.
