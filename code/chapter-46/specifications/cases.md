| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | desk/show desk/show | REVIEW desk/show | Two replacements |
| C02 | desk/show desk/hide | DISJOINT | Different headings |
| C03 | desk/show audit/show | DISJOINT | Different capability |
| C04 | desk/show desk/hide,desk/show | REVIEW desk/show | Second write overlaps |
| C05 | desk/show,desk/hide desk/show,desk/hide | REVIEW desk/hide,desk/show | Two overlaps |
| C06 | desk/show,desk/text desk/text | REVIEW desk/text | Rename destination |
| C07 | desk/a desk/aa | DISJOINT | Exact keys |
| C08 | desk/a,desk/a desk/a | REVIEW desk/a | Repeated touch |
