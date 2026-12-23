| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | a/1/OPEN | APPLY OPEN@1 | First state |
| C02 | a/1/OPEN a/1/OPEN | APPLY,DUP OPEN@1 | Identical redelivery |
| C03 | a/1/OPEN a/1/CLOSE | APPLY,CONFLICT OPEN@1 | Reused identity |
| C04 | b/2/CLOSE a/1/OPEN b/2/CLOSE | GAP,APPLY,APPLY CLOSE@2 | Replay after gap recovery |
| C05 | a/1/OPEN c/3/CLOSE | APPLY,GAP OPEN@1 | Keep last contiguous projection |
| C06 | a/1/OPEN b/2/PAUSE c/3/CLOSE | APPLY,UNKNOWN,GAP OPEN@1 | Unknown event must not advance cursor |
| C07 | a/1/OPEN/blue b/2/CLOSE | APPLY,APPLY CLOSE@2 | Ignore optional metadata for projection |
| C08 | a/1/OPEN b/2/CLOSE z/1/OPEN | APPLY,APPLY,OLD CLOSE@2 | Late distinct identity |
