# 001 · Delivery record

## Setup and foundations

- [x] T001 Review Maven dependencies and add LayeringRulesTest.
- [x] T002 Establish order.api, order.domain and order.persistence.
- [x] T003 Write V1__create_customer_and_orders.sql with both customers.
- [x] T004 Map OrderFailure to problem details in ApiExceptionHandler.
- [x] T005 Map Order and OrderLine and add OrderRepository.

## P1 · Placement

- [x] T006 [P] [US1] Exercise FR-001 and FR-002 in OrderControllerTest and lineLimit.
- [x] T007 [P] [US1] Check FR-003 and FR-006 in exactCentsAndClock.
- [x] T008 [US1] Implement OrderService.place including FR-004 and overflow rejection.
- [x] T009 [US1] Implement CreateOrderRequest and OrderController.create.
- [x] T010 [US1] Exercise readBack and rejectBusinessErrors on PostgreSQL.

## P2 · Retrieval

- [x] T011 [US2] Cover FR-005 and FR-007 with customerHistory and readBack.
- [x] T012 [US2] Implement the descending createdAt and id repository query.
- [x] T013 [US2] Implement list and get, test sizes 100 and 101.

## Acceptance

- [x] T014 Verify the quickstart and run architecture and Maven checks.
- [ ] T015 Measure SC-001 on an agreed workload before making a latency claim. Record concurrency, dataset, warmup, error rate and p95.

Transition register deferred to feature 002. This feature only creates a PLACED receipt.
