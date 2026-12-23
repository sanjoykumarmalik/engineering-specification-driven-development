# Project State

## Current Position

Phase: 7 of 7 (API contract)
Plan: 1 of 1
Status: Reference implementation under review

## Decisions

Amounts have scale two and HALF_EVEN unit rounding. Expiry uses database time. Order history sorts by creation instant and UUID. Cancellation never edits the original replay receipt.

## Blockers

Do not tag a release on unit evidence alone. Run the live Kafka recovery trial, the docs profile comparison, the chosen container profile and human acceptance in a controlled environment.

## Session Continuity

Start with 07-VERIFICATION.md in phases/07-api-docs. Check the actual Git revision and current diff. Summaries in this repository are editorial reference records. No live Claude session or synthetic Git commit history is claimed.

## Quick Tasks Completed

No live quick task has been recorded. The candidate exercise in quick/ remains a proposal.
