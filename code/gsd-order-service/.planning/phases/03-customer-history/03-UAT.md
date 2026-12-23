# Phase 3 · Acceptance worksheet

PostgreSQL UUID ordering makes a deterministic tie breaker. New inserts can still move offset pages.

- [ ] Capped pages exclude the other customer and ties are stable.

Record revision, input, expected observation, observed result, tester and decision. Leave unchecked until independently observed.
