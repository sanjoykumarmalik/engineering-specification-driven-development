| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | F D R I | READY | Display first |
| C02 | F R D I | READY | Refusal first |
| C03 | F D I R | EARLY I | Missing refusal |
| C04 | D F R I | EARLY D | No fixture |
| C05 | F D | PARTIAL | Unfinished |
| C06 | F R R | INVALID | Duplicate |
| C07 | F X | INVALID | Unknown |
| C08 | F R I D | EARLY I | Missing display |
