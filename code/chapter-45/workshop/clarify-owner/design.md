## Context

The earlier console observer shows a decision token. This view receives an authorized snapshot with an episode, owner, target and offer status.

## Goals / Non-Goals

Make outstanding responsibility explicit. Leave eligibility, transfer and scheduling unchanged.

## Decisions

Use a pure formatter after eligibility and access checks. Read names from the same snapshot as the status. For terminal states return HIDDEN to the calling view, which suppresses rendering. Reserve the English sentence for this pilot.

## Risks / Trade-offs

An old snapshot can display stale ownership. Refresh before showing a live view. Full names require an authorized audience. Equal names may require a separate approved identifier. The classroom exercise assumes distinguishable names.

## Migration Plan

Compare both renderings on the same synthetic histories. Preserve the previous formatter for a controlled rollback. A product reviewer must still check comprehension before rollout.
