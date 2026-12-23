# Desk handoff · snapshot revision 1

Decision owner · North desk lead. Scope · one authorized tenant, one correlated episode. Proposed behavior only.

| Binding | Single change from control | Required outcome |
| :--- | :--- | :--- |
| R1 / A | Pending N/N and 4/4 for E41 | SHOW N/E41@4 |
| R1 / B | A with status withdrawn | HIDDEN |
| R2 / C | Pending N/N and 4/4 for E41 | SHOW N/E41@4 |
| R2 / D | C with label revision 5 | REFRESH |

Retain independent coverage for wrong site, trailing revision and a closed offer with stale data. The four rows omit tenant isolation and UI clearing. Never infer those results from this handoff.

For review, record candidate identity, fixture revision, command, exit status, observed values and remaining risks. Reopen the decision if the trusted scope changes.
