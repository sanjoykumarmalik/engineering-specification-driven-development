# Joining human and automated work without losing progress

Persist the workflow instance separately from its definition. A definition names the possible steps. An instance names one candidate, one definition revision and the results already accepted for that pair. An independent branch can finish first. A join must remember which distinct prerequisites have arrived and whether they still describe the current subject.

## C01 · The reviewer accepts the wording before the tests finish

Persist the reviewer identity and subject. Keep the automated obligation open regardless of how many reviewers agree.

## C02 · The automated checks finish before the human decision

Record the runner and fixture revision without manufacturing a human decision. Preserve this branch across a restart.

## C03 · The matching test result arrives after wording approval

Check that both observations refer to the same workflow instance and revision before enabling the join.

## C04 · The human decision arrives after the automated checks

Reach the same joined state in either completion order. Preserve the original event order for audit.

## C05 · The transport redelivers the exact same automated result

Deduplicate by event identity before counting prerequisites. A different result under the same identity needs investigation outside this model.

## C06 · A new candidate arrives while the join waits for dispatch

Invalidate the old permission to proceed. Launch a separate review for the new candidate and preserve the original history.

## C07 · A single worker conditionally claims the joined work

Use a version check so only one owner advances the instance. A second claimant must reload the committed state.

## C08 · The final work receipt matches the claimed instance

Store the completion and next notification durably. A restart after commit should see the recorded result.

