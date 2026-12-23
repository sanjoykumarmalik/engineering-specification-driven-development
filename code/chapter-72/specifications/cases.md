| ID | Input | Expected | Decision |
| :--- | :--- | :--- | :--- |
| C01 | persist | SAVED | The service records the intent for one eligible offer generation |
| C02 | persist claim | OWNED | A worker claims the persisted intention for a bounded interval |
| C03 | persist claim dispatch | INFLIGHT | The worker calls the destination with the stable operation key |
| C04 | persist claim dispatch ack | DONE | The destination confirms one accepted reminder |
| C05 | persist claim dispatch lost | UNCERTAIN | The connection fails after the receiver may have committed |
| C06 | persist claim dispatch lost present | DONE | The destination reports the original operation as accepted |
| C07 | persist claim dispatch lost unavailable | HELD | The lookup service cannot establish what happened |
| C08 | persist claim dispatch lost retry | SAVED | The receiver guarantees safe replay for the still-valid key and payload |
| C09 | ack | INVALID | No ack transition from NEW |
| C10 | persist claim dispatch lost unavailable unavailable | INVALID | No unavailable transition from HELD |
