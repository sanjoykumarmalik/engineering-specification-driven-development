| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | request | LOGGED | The desk creates transfer operation o17 for E41 |
| C02 | request refuse | DENIED | The authority refuses the request before dispatch |
| C03 | request permit | ALLOWED | The policy service permits the current operation |
| C04 | request permit dispatch | SENT | A worker sends attempt a1 using operation o17 |
| C05 | request permit dispatch receipt | APPLIED | The ledger confirms the transfer at ownership revision 23 |
| C06 | request permit dispatch timeout | UNKNOWN | The client connection closes before the reply arrives |
| C07 | request permit dispatch timeout lookup | APPLIED | A later ledger query finds o17 at revision 23 |
| C08 | request permit dispatch receipt close | SETTLED | Operations compares the ledger with the desk display |
| C09 | close | INVALID | No close transition from OPEN |
| C10 | request permit dispatch receipt close timeout | INVALID | No timeout transition from SETTLED |
