| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | M@1 | ACCEPT M@2 | Initial owner |
| C02 | M@1 R@1 | ACCEPT,STALE M@2 | Stale view |
| C03 | M@1 R@2 | ACCEPT,TAKEN M@2 | Current view cannot displace owner |
| C04 | R@1 M@2 | ACCEPT,TAKEN R@2 | Reverse actors |
| C05 | close M@1 | CLOSED,CLOSED -@2 | Closure wins |
| C06 | M@1 close R@3 | ACCEPT,CLOSED,CLOSED M@3 | Historical owner retained |
| C07 | R@0 | STALE -@1 | Old initial revision |
| C08 | M@1 M@2 | ACCEPT,TAKEN M@2 | New command is not a replay |
