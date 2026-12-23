# Evaluating whether the reminder tests detect a boundary defect

Mutation analysis asks whether a suite distinguishes the accepted behavior from a small deliberate change. A mutant is the altered program. A test kills it when the test passes on the original and detects that behavioral difference on the mutant. A surviving mutant is an invitation to investigate the contract, reachability and assertions before judging the team.

## C01 · The unmodified program passes the approved timing examples

Establish a clean control before interpreting any failure. Keep the clock deterministic and record whether the offer is eligible.

## C02 · The experiment changes the threshold comparison in one isolated copy

Keep the rest of the program and test inputs fixed. Multiple simultaneous edits make the cause of a failure difficult to isolate.

## C03 · The modified program cannot compile

Record an invalid experiment separately. A failure before execution cannot demonstrate that the behavioral oracle detected a defect.

## C04 · A passing control test reports the wrong outcome on the altered reader

Confirm the intended assertion failed. A missing dependency or unrelated timeout gives a different kind of evidence.

## C05 · Every existing case still passes after the threshold change

Inspect which inputs reached the comparison and what the test actually asserted. Coverage of a line alone cannot settle this.

## C06 · The team proves no permitted input can distinguish a separate mutant

Retain the argument and domain assumptions. Failing to find a counterexample in a small sample is weaker than proving equivalence.

## C07 · An eligible pending offer at exactly 300 seconds separates the versions

Ask the owner for the expected outcome independently of the current implementation. The equality case should make the reminder due.

## C08 · The new equality case passes on the control and fails on the mutant

Keep the example as a regression test. Repeat neighboring cases to guard against a repair that breaks the interval around the boundary.

