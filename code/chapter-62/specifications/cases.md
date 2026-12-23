| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | submit | QUEUED | Ravi submits build b12 for the training desk |
| C02 | submit alias | CONFLICT | The second account delegates back to Ravi |
| C03 | submit countersign | APPROVED | Meera independently reviews b12 for the named desk |
| C04 | submit countersign edit | STALE | A spelling correction produces b13 after approval |
| C05 | submit countersign edit resubmit | QUEUED | Ravi supplies the new diff and updated test results |
| C06 | submit countersign withdraw | CANCELLED | The business sponsor retracts approval before execution |
| C07 | submit countersign claim | CLAIMED | The deployment worker obtains the single execution claim |
| C08 | submit countersign claim receipt | RECORDED | The target reports the identity actually deployed |
| C09 | alias | INVALID | No alias transition from DRAFT |
| C10 | submit countersign claim receipt withdraw | INVALID | No withdraw transition from RECORDED |
