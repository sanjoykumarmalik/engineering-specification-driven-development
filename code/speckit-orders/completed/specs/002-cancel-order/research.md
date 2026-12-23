# Decisions

A repeated cancellation has one natural target. Once cancelled the order cannot be reinstated here. Preserve the first result for every subsequent valid reason. A request key would address a different problem, duplicate creation, and adds no value to this terminal transition.

Use optimistic locking because the exercise assumes low contention. A check followed by an unconditional write loses races. All production writers would need the same version discipline. A detached stale entity demonstrates version rejection independently of scheduling. An overlapping two-request test is still required for end-to-end conflict evidence.
