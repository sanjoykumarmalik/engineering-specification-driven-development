| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N:N/E41/REVIEW/open | E41 | Open review visible |
| C02 | N:S/E99/REVIEW/open | EMPTY | A different site |
| C03 | N:N/E41/REVIEW/closed | EMPTY | Closed history excluded |
| C04 | N:N/E41/DELIVERED/open | EMPTY | Delivered case outside queue |
| C05 | N:N/E52/REVIEW/open S/E40/REVIEW/open N/E41/REVIEW/open | E41,E52 | Mixed list |
| C06 | S:N/E41/REVIEW/open S/E41/REVIEW/closed | EMPTY | Same local identifier |
| C07 | N:N/E41/REVIEW/open N/E41/REVIEW/open | E41 | Identical repeated record |
| C08 | S:S/E77/REVIEW/open | E77 | Other site has its own queue |
