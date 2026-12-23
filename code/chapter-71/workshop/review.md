# Scoring one task under a fixed evaluation protocol

Define success before observing a model response. Keep the candidate task, approved tests, starting files, tool rights, time limit and scoring policy fixed. A task solved at least once in a group of attempts answers a different operational question from a task solved on every attempt. Keep invalid trials visible and resist quietly replacing inconvenient runs.

## C01 · The first eligible trial passes all required checks

Record its result before starting another attempt. One success alone says little about the reliability of the workflow.

## C02 · The first eligible trial completes with a wrong decision

Retain the failed output and diagnostic. A genuine failure belongs in the denominator even if a later run succeeds.

## C03 · A further clean attempt also satisfies every check

Confirm that the previous solution was unavailable to the next run. A shared working tree can make repeated success meaningless.

## C04 · Another eligible trial fails the same task

Keep both observations and compare causes. Repeated failure may reveal a missing instruction or a flawed task definition.

## C05 · A failure follows one or more successes

The task can still count toward occasional success. It can no longer count toward uninterrupted success for this group.

## C06 · A later attempt succeeds after an earlier failure

Record the recovery without erasing the first attempt. A successful retry has a different cost from first-attempt success.

## C07 · The scorer closes a group containing both outcomes

Report success under the at-least-one rule and failure under the all-attempts rule. The caller checks the planned group size.

## C08 · Every eligible run in the completed group passes

Record the group size alongside the outcome. A perfect observation on a small group is no guarantee about future attempts.

## C09 · The planned attempts end with no passing result

Report failure under both criteria. An attempt limit makes this statement specific to one trial budget.

## C10 · Another valid run succeeds after both outcomes have occurred

Additional successes cannot erase the earlier failure. Preserve the actual attempt count outside this classification.

## C11 · A later eligible run fails in a mixed group

Store the cause without changing the distinction between occasional and uninterrupted success.

