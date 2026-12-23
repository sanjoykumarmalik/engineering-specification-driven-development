# Boundary

HTTP records enter OrderController. OrderService coordinates the domain, repository and JDBC writes inside a transaction. A database flush before the event insert satisfies its foreign key. KafkaDelivery runs separately. The low-volume relay holds a database lock while it waits for acknowledgement. Evaluate leasing before increasing throughput.
