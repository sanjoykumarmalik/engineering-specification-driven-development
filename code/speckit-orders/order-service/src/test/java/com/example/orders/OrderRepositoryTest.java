package com.example.orders;

import com.example.orders.order.persistence.*;
import java.time.Instant;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.*;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql=false)
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
class OrderRepositoryTest {
    static final TestDatabase db = new TestDatabase();
    @DynamicPropertySource static void connect(DynamicPropertyRegistry props) {
        props.add("spring.datasource.url", () -> db.url);
        props.add("spring.datasource.username", () -> db.user);
        props.add("spring.datasource.password", () -> db.password);
    }
    @AfterAll static void stop() throws Exception { db.close(); }

    @Test void tiedTimestampsHaveStablePages(@Autowired OrderRepository orders) {
        for (int i = 0; i < 2; i++) {
            var line = new OrderLine("A",1,BigDecimal.ONE);
            orders.saveAndFlush(new Order("C-100",List.of(line),Instant.EPOCH));
        }
        var first = orders.findByCustomerIdOrderByCreatedAtDescIdDesc("C-100",PageRequest.of(0,1));
        var next = orders.findByCustomerIdOrderByCreatedAtDescIdDesc("C-100",PageRequest.of(1,1));
        assertThat(first.getTotalElements()).isEqualTo(2);
        assertThat(first.getContent().getFirst().id().toString())
                .isGreaterThan(next.getContent().getFirst().id().toString());
    }
}
