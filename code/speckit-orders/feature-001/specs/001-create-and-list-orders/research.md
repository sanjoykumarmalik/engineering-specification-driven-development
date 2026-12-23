# Design decisions · 001

## Line identity

Keep an ordered value collection. A map keyed by product would lose duplicate lines. Independent line entities would add identity and updates the feature never uses. Revisit if a later story addresses an individual line after submission.

## Sorting

Use ascending PostgreSQL UUID order. For canonical lowercase UUIDs the fixed separators and hexadecimal positions preserve byte order. Java UUID natural comparison uses signed components and can disagree across the high bit. Use canonical strings as an independent expectation for small test collections. Neither representation gives a placement timeline.

## Persistence tests

Use PostgreSQL for migrations and collection reads. In-memory substitutes would leave the UUID comparison and production dialect untested. Native test binaries allow the exercise to run without a container daemon. The optional containers profile needs a working Docker environment.

## Local scope

Keep a complete list because the fixture contains few receipts and reconciliation needs them all. Do not extrapolate to a customer portal. That would need caller authorization, bounded retrieval and a separate ordering decision under concurrent changes.
