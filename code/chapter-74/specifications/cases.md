| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | decode | PARSED | An adapter reads a declared record version and known encoding |
| C02 | decode invalid | REFUSED | A record omits its subject or carries a forbidden field |
| C03 | decode validate | VALIDATED | The record has a subject, policy key and evidence reference |
| C04 | decode validate unsupported | REFUSED | The requested policy version is absent from the trusted catalog |
| C05 | decode validate resolve | BOUND | The host resolves the exact approved policy for this project |
| C06 | decode validate resolve deny | BLOCKED | The policy identifies an unresolved requirement |
| C07 | decode validate resolve allow | ELIGIBLE | The supplied observations meet the selected policy |
| C08 | decode validate resolve allow record | RECORDED | The caller records the exact decision and input identities |
| C09 | allow | INVALID | No allow transition from RAW |
| C10 | decode validate resolve allow record validate | INVALID | No validate transition from RECORDED |
