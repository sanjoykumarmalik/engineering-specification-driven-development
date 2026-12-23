# Acceptance register

| ID | Phase | Observable result | Witness |
| :--- | :--- | :--- | :--- |
| ORD-01 | 1, 2 | One to fifty items, one currency, rounded totals, 201 and Location | MoneyTest, fetch |
| ORD-02 | 2 | Fetch a UUID or return a specific 404 | fetch |
| ORD-03 | 1, 2 | Cancel PLACED or CONFIRMED, retry 204, reject SHIPPED with 409 | transitions |
| ORD-04 | 3 | Newest first within customer, tie by descending UUID, size 1 to 100 | paging |
| NFR-01 | 2 | Problem details with field names on bean validation errors | problems |
| NFR-02 | 1 | Flyway owns DDL and Hibernate validates it | reload |
| EVT-01 | 4 | Order and OrderPlaced commit together | rollback |
| EVT-02 | 5 | Lost acknowledgement can resend the same event ID | redelivery and pending broker trial |
| KEY-01 | 6 | Same customer and key replay for 24 hours, changed request 422 | replay and race |
| DOC-01 | 7 | Document outcomes and compare generated paths | OpenAPI contract and optional docs profile |

All method names reference OrderApiTest unless another class is named. The reload method is in OrderRepositoryTest. EVT-02 and DOC-01 need external checks before release.
