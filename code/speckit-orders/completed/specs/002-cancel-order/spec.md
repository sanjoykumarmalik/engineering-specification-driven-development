# Feature 002 · Cancel one order

A support clerk needs to stop a purchase before dispatch. A lost response must not let a later caller change the original cancellation record. The service is a local exercise. Use synthetic data and a known order identifier.

## Clarifications

The reason is required on every attempt, including retries. Use nonblank text under Java String.isBlank semantics, at most 500 UTF-16 code units, without the zero character. Preserve accepted whitespace. Supply well-formed Unicode. The first committed cancellation owns both fields. A valid sequential retry may supply different text. A concurrent loser must reread. Dispatch is simulated through fixtures only.

## US1 · Record or recover a cancellation (P1)

- CAN-01 Given a PLACED order, accepting a valid reason MUST return 200 and persist CANCELLED, the original identifier and lines, submitted reason and a UTC instant. Listing MUST show the same receipt.
- CAN-02 A valid retry of a CANCELLED order MUST return 200 with the same receipt and no new write.
- CAN-03 A SHIPPED order MUST remain SHIPPED and return 409.
- CAN-04 Invalid reason input MUST return 400 before lookup or change, even on retry.
- CAN-05 An absent well-formed identifier with valid input MUST return 404 with detail `Order not found.`
- CAN-06 A stale writer using the version mechanism MUST fail without overwriting the winner. A cancellation that loses a version race MUST surface 409. After a conflict reread before deciding on another attempt.

## Acceptance

A dropped receipt followed by a valid retry with different text yields identical JSON values. After the sequence, a newly placed order has version one and the first reason. Both a completed shipment and a committed cancellation survive a competing incompatible request. A reviewer must separately assess HTTP translation of a concurrent cancellation failure.
