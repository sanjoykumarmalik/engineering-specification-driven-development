| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A/show,B/hide,C/show,D/refresh D/refresh,C/show,B/hide,A/show | PARITY | Different order |
| C02 | A/show A/show | LEFT MISSING | Shared omission |
| C03 | A/show,B/hide,C/show,D/show A/show,B/hide,C/show,D/show | LEFT WRONG D | Shared mistake |
| C04 | A/show,B/hide,C/show,D/refresh A/show | RIGHT MISSING | Partial report |
| C05 | A/show,A/show A/show | LEFT INVALID | Duplicate |
| C06 | A/show,B/hide,C/show,D/refresh A/show,B/show,C/show,D/refresh | RIGHT WRONG B | Withdrawal |
| C07 | A/show,B/hide,C/show,D/refresh A/show,B/hide,C/show,D/refresh | PARITY | Agreement |
| C08 | X/show X/show | LEFT INVALID | Unsupported ID |
