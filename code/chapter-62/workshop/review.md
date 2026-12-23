# Independent approval of a release candidate

Separate the identity that proposes a change from the authority that accepts its risk and the process that executes it. Delegation makes a principal's effective authority more important than the name on the process. Bind the decision to a particular candidate, target and policy revision. Editing the candidate creates a different question for the reviewer.

## C01 · Ravi submits build b12 for the training desk

Freeze the build, deployment target and policy revision together. Reviewers should see enough evidence to reproduce that selection.

## C02 · The second account delegates back to Ravi

Resolve the chain to its effective principal before counting approvals. Multiple credentials do not necessarily establish independent judgment.

## C03 · Meera independently reviews b12 for the named desk

Check that the reviewer is eligible for this target and that the reviewed facts have remained stable.

## C04 · A spelling correction produces b13 after approval

Even a small correction can change the shipped bytes. Under the chosen whole-build policy, send the new identity back to review.

## C05 · Ravi supplies the new diff and updated test results

Retain the previous decision as history. The new request must carry its own subject and cannot borrow the old signature.

## C06 · The business sponsor retracts approval before execution

Stop queued execution and recheck the authoritative decision immediately before committing an effect.

## C07 · The deployment worker obtains the single execution claim

Perform claim and eligibility checks within one controlled transition. Two workers seeing the same approval must not both spend it.

## C08 · The target reports the identity actually deployed

Compare the receipt with the claimed subject. An accepted queue message alone does not establish which build is running.

