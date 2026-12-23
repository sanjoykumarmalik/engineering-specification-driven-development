| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | A:A>B | A,B | Direct consumer |
| C02 | A:B>C,A>B | A,B,C | Reverse declaration order |
| C03 | A:B>D,C>D,A>B,A>C | A,B,C,D | Shared dependent |
| C04 | Z:A>B,B>C | Z | Isolated edit |
| C05 | B:A>B,B>C | B,C | Avoid upstream invalidation |
| C06 | C:C>B,B>C | B,C | Cycle terminates |
| C07 | A:A>B,A>B | A,B | Repeated link |
| C08 | A:C>D,B>C,A>B | A,B,C,D | Three levels |
