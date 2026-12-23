| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | ASK | BLOCK@0 | No evidence |
| C02 | TEST APPROVE ASK | READY@0 | Review covers current revision |
| C03 | TEST APPROVE EDIT TEST ASK | BLOCK@1 | Successful retest cannot carry approval |
| C04 | APPROVE TEST ASK | BLOCK@0 | Premature approval ignored |
| C05 | TEST APPROVE FAIL TEST ASK | BLOCK@0 | Revocation requires new approval |
| C06 | TEST APPROVE EDIT TEST APPROVE ASK | READY@1 | Reapproved candidate |
| C07 | TEST EDIT APPROVE ASK | BLOCK@1 | Old tests |
| C08 | EDIT EDIT TEST APPROVE ASK | READY@2 | Multiple edits |
