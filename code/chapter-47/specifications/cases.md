| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A,B A,B,C - | COVERED | Add case |
| C02 | A,B A,C - | LOST B | Equal count |
| C03 | A,B A B | COVERED | Approved retirement |
| C04 | A,B A,B B | RETIREMENT_ERROR | Still active |
| C05 | A,B A C | RETIREMENT_ERROR | Unknown retirement |
| C06 | C,A,B A - | LOST B,C | Two omissions |
| C07 | A - A | COVERED | Set accounting only |
| C08 | A,B C,D,E - | LOST A,B | More examples but weaker coverage |
