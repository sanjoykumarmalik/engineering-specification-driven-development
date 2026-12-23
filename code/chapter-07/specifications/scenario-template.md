# Scenario design and acceptance review

Record the rule ID and revision, actor, outcome, scope, responsible owner and disputed alternative.

## Concrete history

| Step | Event and actor | Time or ordering constraint | Fact visible to that actor | Required observation |
| :--- | :--- | :--- | :--- | :--- |
| Given | Identify the resource, starting obligations and authority | Name the time basis | Specify the snapshot | Establish the starting state |
| When | Name the action | State its order against competing work | Identify what may be stale | Name the observation point |
| Then | Identify the affected party | Set an observation window | Identify independent evidence | Include required and forbidden effects |

## Review prompts

1. Which plausible implementation would pass the ordinary example and fail this one?
2. Change one input or ordering. What must change and what must stay invariant?
3. Where would an unwanted extra effect appear? Can the observer see duplicates?
4. Does the example need an intermediate assertion or a shorter history?
5. How do we know the observation window is complete?
6. What remains unproved after the example passes?

## Evidence plan

| Criterion | Scenario pair | Observer and correlation key | Negative control | Evidence scope | Remaining owner |
| :--- | :--- | :--- | :--- | :--- | :--- |
| Stable rule ID | Distinguishing histories | Identify the independent record | Change that must be detected | Model, integration or field | Assign unresolved work |
