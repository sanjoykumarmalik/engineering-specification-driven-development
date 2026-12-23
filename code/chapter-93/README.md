# Chapter 93 · Architecture review

For the parallel shop case study, use the [Order Service](../gsd-order-service/README.md) and its [course guide](../gsd-order-service/docs/COURSE-MAP.md). The instructions below belong to the separate OrderFlow lab.

Work from the extracted book root with JDK 21. Run the [lock schedule model](LockOrder.java) independently of the application.

```powershell
java ./code/chapter-93/LockOrder.java
if ($LASTEXITCODE -ne 0) { throw 'Inspect the lock schedule example' }
```

Expect four request pairs. Two opposite-order pairs have two stalled histories each when locks follow the client. Every sorted pair has zero stalled histories under the assumptions in [the chapter](../../book/chapter-93.md). This program does not connect to PostgreSQL.

Compare the [transaction decision](transaction.md) and [review sheet](review.md) with the [shared plans](../gsd-orderflow/README.md). Preserve the authored blueprint for replay. Add project decisions only in your own working project.
