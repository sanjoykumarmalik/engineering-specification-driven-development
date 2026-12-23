# Tasks · Cancel an order

Completed reference. All Java sources share package com.example.orders under src/main/java or src/test/java.

## Setup

- [x] T001 Compare contracts/cancel.md with the first feature's GET contract and identify incompatible readers.

## US1 · Cancel and recover

- [x] T002 [US1] CAN-01 Add cancelOnce to OrdersTest.java for submission and reread.
- [x] T003 [US1] CAN-02 Add retryKeepsReceipt to OrdersTest.java for changed reason and version.
- [x] T004 [US1] CAN-03 Add rejectShipped to OrdersTest.java with a committed fixture.
- [x] T005 [US1] CAN-04 Add invalidReason to OrdersTest.java including both length boundaries.
- [x] T006 [US1] CAN-05 Add unknownOrder to OrdersTest.java with problem detail.
- [x] T007 [US1] CAN-06 Add staleWriter to OrdersTest.java for persistence rejection and record failures.
- [x] T008 [US1] Apply src/main/resources/db/migration/V2__cancellation.sql and change PurchaseOrder.java.
- [x] T009 [US1] Implement the transaction in OrderService.java and the route and errors in OrderController.java and OrderErrors.java.

## Review

- [x] T010 Run clean verification and compare the report with the register. Flag untested HTTP race handling for review.

## Transition evidence

| Rule | Task | Test |
| :--- | :--- | :--- |
| CAN-01 | T002 | cancelOnce |
| CAN-02 | T003 | retryKeepsReceipt |
| CAN-03 | T004 | rejectShipped |
| CAN-04 | T005 | invalidReason |
| CAN-05 | T006 | unknownOrder |
| CAN-06 | T007 | staleWriter |
