| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | N/E41/1 | NEW count=1 | One eligible offer |
| C02 | N/E41/1 N/E41/1 | NEW,SEEN count=1 | Repeat scan |
| C03 | N/E41/1 N/E41/2 | NEW,NEW count=2 | Reoffer |
| C04 | N/E41/1 S/E41/1 | NEW,NEW count=2 | Different site |
| C05 | N/E41/1 N/E42/1 | NEW,NEW count=2 | Different case |
| C06 | N/E41/1 N/E41/2 N/E41/1 | NEW,NEW,SEEN count=2 | Late retry |
| C07 | N/E41/1 N/E41/1 N/E41/1 | NEW,SEEN,SEEN count=1 | Repeated scan |
| C08 | N/E41/2 N/E41/1 | NEW,NEW count=2 | Identity independent of order |
