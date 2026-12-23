| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | human | HUMAN | The reviewer accepts the wording before the tests finish |
| C02 | tests | TESTED | The automated checks finish before the human decision |
| C03 | human tests | BOTH | The matching test result arrives after wording approval |
| C04 | tests human | BOTH | The human decision arrives after the automated checks |
| C05 | tests tests | TESTED | The transport redelivers the exact same automated result |
| C06 | human tests revise | STALE | A new candidate arrives while the join waits for dispatch |
| C07 | human tests claim | CLAIMED | A single worker conditionally claims the joined work |
| C08 | human tests claim finish | COMPLETE | The final work receipt matches the claimed instance |
| C09 | claim | INVALID | No claim transition from OPEN |
| C10 | human tests claim finish tests | INVALID | No tests transition from COMPLETE |
