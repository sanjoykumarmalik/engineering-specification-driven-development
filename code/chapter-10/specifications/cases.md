| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | 30/4 | PASS 1/1 cents=4.00 | Threshold included |
| C02 | 31/4 | FAIL 0/1 cents=NA | Late request still costs money |
| C03 | MISS/2 | FAIL 0/1 cents=NA | No missing denominator |
| C04 | EXEMPT/3 | NO_DATA 0/0 cents=NA | No eligible episodes |
| C05 | 2/3 MISS/2 8/4 | FAIL 2/3 cents=4.50 | Count failed attempt spend |
| C06 | EXEMPT/3 2/1 | PASS 1/1 cents=4.00 | Shared spend retained |
| C07 | 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 MISS/1 | PASS 19/20 cents=1.05 | Exactly at 95 percent |
| C08 | 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 1/1 MISS/1 | FAIL 18/19 cents=1.06 | One fewer success |
