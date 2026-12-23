| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | invalid | REFUSED | The request contains an unsupported field or unknown case |
| C02 | read | OBSERVED | The service authorizes a request for b12 and C06 |
| C03 | read propose | PREPARED | The assistant drafts a short desk summary for the review thread |
| C04 | read propose changed | CANCELLED | A new destination or amended summary appears after preparation |
| C05 | read propose approve | GRANTED | An eligible person confirms the exact staged summary |
| C06 | read propose approve expired | CANCELLED | The authorization window closes before execution |
| C07 | read propose approve execute | SENT | The service consumes the authorization for one logical publication |
| C08 | read propose approve execute receipt | CONFIRMED | The destination returns a matching publication reference |
| C09 | approve | INVALID | No approve transition from START |
| C10 | read propose approve execute receipt receipt | INVALID | No receipt transition from CONFIRMED |
