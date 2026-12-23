# Tasks · Create and list orders

Completed reference. During development start with open boxes. These entries state the intended work sequence. For actual execution history consult the developing team's work log.

## Phase 1 · Setup

- [x] T001 Confirm the Java baseline in `pom.xml` and loopback, schema validation and number binding settings in `src/main/resources/application.properties`.

## Phase 2 · Foundation

- [x] T002 Prepare isolated PostgreSQL startup for acceptance checks in `src/test/java/com/example/orders/TestDatabase.java`.

## Phase 3 · Record a slip

- [x] T003 [US1] Write the creation portion of `placeOrder` in `src/test/java/com/example/orders/OrdersTest.java` for FR-001 and SC-001. Include repeated lines and the inclusive upper bound.
- [x] T004 [US1] Write the submission portion of `rejectInvalid` in `src/test/java/com/example/orders/OrdersTest.java` for FR-002 and SC-001, including an empty result in storage after rejections.
- [x] T005 [P] [US1] Create parent and ordered child storage in `src/main/resources/db/migration/V1__orders.sql` per `data-model.md` fields `PurchaseOrder.id`, `PurchaseOrder.customerId`, `PurchaseOrder.status`, `PurchaseOrder.version`, `PurchaseOrder.lines`, `Line.sku` and `Line.quantity`.
- [x] T006 [P] [US1] Map `data-model.md` fields `PurchaseOrder.id`, `PurchaseOrder.customerId`, `PurchaseOrder.status`, `PurchaseOrder.version`, `PurchaseOrder.lines`, `Line.sku` and `Line.quantity` in `src/main/java/com/example/orders/PurchaseOrder.java`. Define `src/main/java/com/example/orders/OrderRepository.java`.
- [x] T007 [US1] Save the complete slip within one transaction in `src/main/java/com/example/orders/OrderService.java` for FR-001.
- [x] T008 [US1] Implement submission and problem responses in `src/main/java/com/example/orders/OrderController.java` and `src/main/java/com/example/orders/OrderErrors.java` for FR-001 and FR-002. Validate `data-model.md` fields `PurchaseOrder.customerId`, `PurchaseOrder.lines`, `Line.sku` and `Line.quantity`. Check the creation and rejection cases.

## Phase 4 · Reconcile slips

- [x] T009 [US2] Write `listOrders` and add reread and invalid lookup assertions to `placeOrder` and `rejectInvalid` in `src/test/java/com/example/orders/OrdersTest.java` for FR-002, FR-003, SC-001 and SC-002.
- [x] T010 [US2] Write `isolateCustomers` in `src/test/java/com/example/orders/OrdersTest.java` for FR-004 and SC-002.
- [x] T011 [US2] Implement exact ordered selection in `src/main/java/com/example/orders/OrderRepository.java` and transactional mapping in `src/main/java/com/example/orders/OrderService.java` for FR-003 and FR-004.
- [x] T012 [US2] Expose listing and validate `data-model.md` field `PurchaseOrder.customerId` in `src/main/java/com/example/orders/OrderController.java` for FR-002 and FR-003.

## Phase 5 · Review

- [x] T013 Run clean verification from `pom.xml` and inspect `target/surefire-reports/TEST-com.example.orders.OrdersTest.xml` for the four named methods. Compare observed coverage with SC-001 and SC-002.

## Dependencies and parallel work

Run phases in order. T005 and T006 can be drafted concurrently once the schema names and request records are agreed. Compile the integrated changes after the web records exist. Two changes to OrdersTest share a file. Sequence them. For an independent US1 checkpoint run only creation and rejection before adding the US2 assertions.
