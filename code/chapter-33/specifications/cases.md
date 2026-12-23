| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a,b b,a | SAME | Reordered |
| C02 | a,b a | BLOCK b | Removed |
| C03 | a,b a,c | BLOCK b | Replacement |
| C04 | a a,b | REVIEW b | New capability |
| C05 | a,b c,d,e | BLOCK a,b | Longer but incomplete |
| C06 | a,b,c a,b,c | SAME | Stable |
| C07 | a a,a | SAME | Set comparison only |
| C08 | a a,z,b | REVIEW b,z | Sort additions |
