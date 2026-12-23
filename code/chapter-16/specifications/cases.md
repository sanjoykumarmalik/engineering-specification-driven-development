| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | src/Route.java | IN_SCOPE | Approved target |
| C02 | src/Receipt.java src/Route.java | IN_SCOPE | Both files allowed |
| C03 | tests/Route.java | REVIEW tests/Route.java | Same filename in held cases |
| C04 | spec/route.md | REVIEW spec/route.md | Agreement is independent |
| C05 | src/Helper.java | REVIEW src/Helper.java | New dependency requires review |
| C06 | src/Route.java tests/A.java | REVIEW tests/A.java | Mixed change |
| C07 | src/route.java | REVIEW src/route.java | Canonical repository spelling |
| C08 | a.md b.md | REVIEW a.md,b.md | List all surprises |
