# Risks

A replay table without concurrency control lets two first attempts write. A count query without a customer predicate leaks another buyer's history. A retry after send can duplicate a business effect. Each must have its own negative example. An old failing event can starve later rows. Define retry isolation, alerting and a dead-letter procedure before operating a relay.
