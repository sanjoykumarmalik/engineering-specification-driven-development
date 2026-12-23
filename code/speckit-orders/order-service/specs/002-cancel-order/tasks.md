# 002 · Cancellation

- [x] T001 Review contract and V2__order_cancellation.sql.
- [x] T002 [US1] CAN-01 verify cancelOnce in OrderApiTest.
- [x] T003 [US1] CAN-02 verify retryKeepsReceipt in OrderApiTest.
- [x] T004 [US1] CAN-03 verify rejectShipped in OrderApiTest.
- [x] T005 [US1] CAN-04 verify invalidReason in OrderApiTest.
- [x] T006 [US1] CAN-05 verify unknownOrder in OrderApiTest.
- [x] T007 [US1] CAN-06 verify staleWriter in OrderApiTest.
- [x] T008 Add versioned transition to Order and flush in OrderService.
- [x] T009 Validate CancelOrderRequest and map conflicts in ApiExceptionHandler.
- [x] T010 Verify the saved receipt through the HTTP quickstart.

## Transition evidence

| Rule | Task | Test |
| :--- | :--- | :--- |
| CAN-01 | T002 | cancelOnce |
| CAN-02 | T003 | retryKeepsReceipt |
| CAN-03 | T004 | rejectShipped |
| CAN-04 | T005 | invalidReason |
| CAN-05 | T006 | unknownOrder |
| CAN-06 | T007 | staleWriter |
