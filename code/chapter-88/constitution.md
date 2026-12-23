# OrderFlow decision rules

## I. Conservation

Each unit held by an order may be returned to availability at most once. A paid order retains its allocation. A stock release and its event commit with the order change or none survive.

## II. Time

Use the recorded deadline of the order and evaluate time after obtaining exclusive access to its decision. Define the result at equality. No verified deadline means manual review.

## III. Evidence

Any automated lifecycle change must include a competing writer, a failed commit and a repeated attempt. Keep a production rollout decision separate from model approval.

## Governance

The operations lead and the payment owner must agree on amendments affecting payment priority. Retain the previous rules and recheck affected examples. Classroom version 1.0.0, 23 December 2026.
