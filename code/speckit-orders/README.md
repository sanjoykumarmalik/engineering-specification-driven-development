# Order Service · Part XX

**Start the [B2B course workshop](order-service/README.md)** for the two complete features, newest-first history, duplicate rejection and the [course map](order-service/docs/COURSE-MAP.md). The three snapshots below form a separate support exercise. Never share databases or feature files between the exercises.

Begin with [Chapter 101](../../book/chapter-101.md). This project follows a support representative investigating two purchases. It is independent of the OrderFlow application. It uses Java 21 and Spring Boot 3.5.7 for continuity with the preceding workshops. The dependency pins reproduce a teaching environment. Review supported versions before starting a new production project.

| Starting point | Purpose | Evidence |
| :--- | :--- | :--- |
| [Baseline](baseline/) | Copy to an empty working directory outside the book, then follow [the setup lab](../chapter-101/README.md) | Packages without behavior tests |
| [First feature](feature-001/) | Review [the specification](../chapter-102/README.md) and [test the lookup](../chapter-103/README.md) | Four tests and a separate query mutation |
| [Completed service](completed/) | Review [cancellation](completed/specs/002-cancel-order/spec.md) and [the extension](../chapter-104/README.md) | Ten tests including the original four |

Each folder is a standalone Maven root. Do not overlay the folders. For a live Spec Kit session, keep working in the initialized copy of the baseline. The two later snapshots contain the reviewed documents and source. They omit generated Spec Kit infrastructure, the installed override and transient feature selection. Install the override in the initialized working copy with the Chapter 104 script. Compare generated artifacts with the snapshots before accepting edits.

## Local run

Use JDK 21, Maven 3.9.11, Git and PowerShell 7.4 or later. From feature-001 or completed run `mvn clean verify` as a non-root user. The default tests start a temporary PostgreSQL 16.12 server through Zonky. Allow Maven dependency downloads. With an available Docker daemon, `mvn -Pcontainers clean verify` selects Testcontainers. Never point tests at a shared database. The [first HTTP trial](feature-001/specs/001-create-and-list-orders/quickstart.md) and [second trial](completed/specs/002-cancel-order/quickstart.md) describe local use with an empty disposable PostgreSQL database. The earlier specification inside completed records the first milestone. Expect ten tests there. Apply the [contract changes](completed/specs/002-cancel-order/contracts/cancel.md) to the earlier GET description.

No authenticated caller or tenant isolation is implemented. The service binds to loopback and accepts synthetic data. Customer filtering is a query operation. It cannot authorize a caller. The workflow is a review example and must be adapted before hosted use.
