---
status: partial
phase: 03-release
source: [03-01-SUMMARY.md]
started: 2026-12-23T09:10:00Z
updated: 2026-12-23T09:25:00Z
---

## Current Test

number: 3
name: Identity integration
expected: A real test token for a different audience is refused.
awaiting: isolated issuer

## Tests

### 1. Successful training purchase
expected: A signed-in buyer sees a pending order with the expected stock adjustment.
result: pass

### 2. Second submission
expected: Two deliberate purchases use distinct order identifiers.
result: pass

### 3. Identity integration
expected: A real test token for a different audience is refused.
result: blocked
blocked_by: third-party
reason: No isolated issuer has been provisioned.

## Summary

total: 3
passed: 2
issues: 0
pending: 0
skipped: 0
blocked: 1

## Gaps
