# Phase 6 · Acceptance worksheet

A transaction-scoped advisory lock serializes each pair under PostgreSQL READ COMMITTED. An expired record is deleted lazily on reuse.

- [ ] The same key returns the first receipt after cancellation and produces one order under contention.

Record revision, input, expected observation, observed result, tester and decision. Leave unchecked until independently observed.
