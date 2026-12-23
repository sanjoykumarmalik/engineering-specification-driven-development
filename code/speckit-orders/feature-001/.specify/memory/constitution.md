# Order Service Constitution

## Core principles

### I. Observable contracts

Every new operation MUST have an example of success, an applicable failure example and an agreed interface in the feature directory before implementation. A reviewer traces each example to a requirement so a client can predict the result independently of the Java code.

### II. A single write boundary

Web controllers MUST delegate business changes to a service. Every change to an order MUST commit as one transaction. Review the call path and exercise rejected input against PostgreSQL because a partial order is a different purchase.

### III. Reproducible storage

Schema changes MUST use new Flyway migrations. Hibernate MUST validate the schema. Start verification against an empty PostgreSQL database so a developer's manual table changes cannot make a broken migration appear to work.

### IV. Evidence before acceptance

Each story MUST have an executable acceptance test written before its behavior. Record an observed failure and its cause in the work log during development. An infrastructure failure cannot demonstrate missing behavior. Before acceptance a reviewer MUST examine a clean Maven verification run with the expected tests present and no failures, errors or skips. A completed reference snapshot alone cannot establish the order in which work happened.

### V. Local data boundary

This teaching service MUST bind to loopback and use synthetic data. Keep credentials outside source control. Review configuration and fixtures before running. Filtering by customer provides no caller identity. Deployment beyond the lab requires separate security design and approval.

## Review procedure

Compare the proposal with these principles during planning and after design. Stop on conflicts. Record a decision with a responsible reviewer before changing the plan.

## Governance

Product and engineering reviewers approve amendments together. Record the reason, date, version and affected features. Increment the major version for incompatible changes, minor for new obligations and patch for wording fixes. Revisit open plans after any substantive change.

**Version** 1.0.0 · **Ratified** 2026-12-23 · **Last amended** 2026-12-23
