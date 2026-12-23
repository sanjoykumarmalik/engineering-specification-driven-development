# Runtime map

OrdersApplication discovers api, application, persistence and config. Creation follows OrderController.create to OrderService.place to Order.create. The repository flushes before two JDBC inserts. Delivery follows KafkaDelivery.deliver to OutboxRelay.publishOne, with no call back into placement.
