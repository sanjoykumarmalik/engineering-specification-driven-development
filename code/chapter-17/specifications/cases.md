| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | 6:rule/2 case/2 code/2 | rule,case,code | Exact fit |
| C02 | 5:rule/2 case/2 code/2 | INCOMPLETE | Never drop code |
| C03 | 8:rule/1 code/2 | INCOMPLETE | Missing decision example |
| C04 | 8:case/2 code/2 | INCOMPLETE | Missing rule |
| C05 | 8:history/2 code/2 case/1 rule/2 log/3 | rule,case,code,log | Priority independent of file order |
| C06 | 7:rule/2 case/2 code/1 log/4 history/1 | rule,case,code,history | Skip large optional item |
| C07 | 6:rule/2 case/9 code/2 | INCOMPLETE | Oversized essential evidence |
| C08 | 9:rule/1 case/2 code/2 note/1 | rule,case,code | Ignore unrelated category |
