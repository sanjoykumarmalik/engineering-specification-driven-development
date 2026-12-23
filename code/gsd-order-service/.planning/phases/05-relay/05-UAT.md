# Phase 5 · Acceptance worksheet

A crash after send and before database commit can produce a second delivery. Deduplicate at the consumer in the same transaction as its effect.

- [ ] One simulated lost acknowledgement gives two identical payloads and no third send.

Record revision, input, expected observation, observed result, tester and decision. Leave unchecked until independently observed.
