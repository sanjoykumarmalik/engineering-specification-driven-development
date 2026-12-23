package com.example.orders.config;

import com.example.orders.application.OutboxRelay;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.*;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableScheduling
@ConditionalOnProperty(name="orders.relay.enabled", havingValue="true")
public class KafkaDelivery {
    private final OutboxRelay relay;
    private final KafkaTemplate<String, String> kafka;

    public KafkaDelivery(OutboxRelay relay, KafkaTemplate<String, String> kafka) {
        this.relay = relay;
        this.kafka = kafka;
    }

    @Scheduled(fixedDelay = 1000)
    public void deliver() throws Exception {
        relay.publishOne((id, payload) ->
                kafka.send("order-placed.v1", id, payload).get(10, TimeUnit.SECONDS));
    }
}
