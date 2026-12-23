| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ACK | EMPTY/0/0 | No obligation |
| C02 | SAVE CRASH | PENDING/0/0 | Intent survives |
| C03 | SAVE LOST | PENDING/1/1 | Receiver ahead |
| C04 | SAVE LOST CRASH ACK | DONE/2/1 | Reconcile after recovery |
| C05 | SAVE ACK CRASH ACK | DONE/1/1 | Completed work suppressed |
| C06 | SAVE LOST LOST ACK | DONE/3/1 | Repeated ambiguity |
| C07 | SAVE SAVE ACK | DONE/1/1 | Same job |
| C08 | SAVE CRASH CRASH ACK | DONE/1/1 | Several restarts |
