# Chapter 102 · Review a feature before writing Java

**B2B course route.** Open the [standalone service](../speckit-orders/order-service/README.md) and follow [workshop sessions 6–8](../speckit-orders/order-service/docs/WORKSHOP.md). The rest of this lab covers the separate support exercise.

Read the [chapter](../../book/chapter-102.md). For the live path use the separate Git workspace from Chapter 101. For a paper exercise read the [constitution](../speckit-orders/feature-001/.specify/memory/constitution.md), [spec](../speckit-orders/feature-001/specs/001-create-and-list-orders/spec.md), [model](../speckit-orders/feature-001/specs/001-create-and-list-orders/data-model.md), [contract](../speckit-orders/feature-001/specs/001-create-and-list-orders/contracts/orders.yaml) and [tasks](../speckit-orders/feature-001/specs/001-create-and-list-orders/tasks.md).

In a private copy propose a uniqueness constraint on order plus SKU. Ask a second reader to submit PEN, PAD, PEN. Trace the rejected third line back to FR-001. Preserve the original behavior by identifying a line by position within its order. Then change exact selection to prefix selection. Predict the extra receipt for C1 when C10 has a purchase. Locate T010 and T011.

Record each defect, the example that exposes it, the document to fix and the implementation check still required. The first correction belongs in storage design and the second in selection logic. Neither requires a new product rule. Keep all implementation boxes open in your own project until work is done. Use [Chapter 103](../../book/chapter-103.md) for execution.
