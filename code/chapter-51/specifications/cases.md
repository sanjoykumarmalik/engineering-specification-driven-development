| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | proposal/scope | OK | Context only |
| C02 | specs/scope,preserve | OK | Spec rule present |
| C03 | tasks/scope,replay | OK | Task rule present |
| C04 | design/scope,preserve | SPEC_RULE | Rule leaked |
| C05 | tasks/scope,preserve,replay | SPEC_RULE | Too broad |
| C06 | specs/preserve | CONTEXT | Missing global |
| C07 | specs/scope | SPEC_RULE | Missing specific |
| C08 | proposal/scope,replay | TASK_RULE | Unexpected task rule |
