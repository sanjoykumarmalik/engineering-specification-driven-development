| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | submit | REVIEW | Maya requests South in T from 17:42 until 18:00 |
| C02 | submit crossTenant | REFUSED | The revised request also names a warehouse belonging to U |
| C03 | submit approve | ARMED | An independent duty manager approves the unchanged assignment |
| C04 | submit approve begin | ACTIVE | The clock reaches the inclusive start and membership is current |
| C05 | submit approve begin read | ACTIVE | Maya reads a correlated South offer just before the cutoff |
| C06 | submit approve begin revoke | STOPPED | The relief supervisor arrives early and the manager revokes coverage |
| C07 | submit approve begin expiry | STOPPED | The clock reaches 18:00 exactly during a refresh |
| C08 | submit approve begin revoke reconcile | CLOSED | The desk verifies that access has ended and cases have owners |
| C09 | approve | INVALID | No approve transition from NEW |
| C10 | submit approve begin revoke reconcile submit | INVALID | No submit transition from CLOSED |
