# Change title

Record the identifier, revision, approval status, accountable decision maker and affected release.

## Outcome and boundary

What must improve for whom? What harm is unacceptable? State the cost of waiting. Identify the first irreversible action, the system that controls it, assumptions, exclusions and a condition that would invalidate the design.

## Terms, identity and authority

Define each ambiguous term through observable evidence. Identify the resource, actor, tenant, operation ID, version, preconditions and authorization boundary. Specify how to distinguish a repeated request from a new request.

## Behavioral contract

| Rule ID | Starting state | Event and guard | Reply | New state | Required work | Forbidden work | Example ID |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| Fill in | Include prior obligations | Include competing events | Customer meaning | Include version | Owner and deadline | Include losses and duplicates | Link to evidence |

Define precedence and the outcome for unlisted, stale, duplicated and late events. Identify invariants and a recovery path for every waiting state. State what must commit together.

## Operating contract

| Signal | Population and clock | Target | Data source | Response and owner |
| :--- | :--- | :--- | :--- | :--- |
| Fill in | Include time origin and exclusions | Justify the threshold | Include missing telemetry | State what remains blocked |

Describe evidence access, sensitive data handling, review ownership, shift handover and the response to lost acknowledgements.

## Verification and release

| Rule | Counterexample | Test environment | Required observation | Evidence and revision | Decision owner |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Fill in | What could falsely pass? | Model, integration or field | Observe both sides | Mark pending work explicitly | Name the accountable role |

Specify the pilot population, stop condition, safe rollback, reconciliation procedure and resumption authority. Record open questions and which decisions they block. Remove sections that have no bearing on the change.
