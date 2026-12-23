package com.example.orders;

import org.springframework.test.annotation.DirtiesContext;
import com.example.orders.domain.Order;
import com.example.orders.domain.*;
import com.example.orders.persistence.OrderRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.*;
import org.springframework.test.context.*;
import org.springframework.beans.factory.annotation.Autowired;
import static org.assertj.core.api.Assertions.*;

@DataJpaTest(properties="spring.jpa.hibernate.ddl-auto=validate")
@AutoConfigureTestDatabase(replace=AutoConfigureTestDatabase.Replace.NONE)
@DirtiesContext
class OrderRepositoryTest {
    static final TestDatabase db = new TestDatabase();

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", () -> db.url);
        r.add("spring.datasource.username", () -> db.user);
        r.add("spring.datasource.password", () -> db.password);
    }
    @AfterAll static void close() throws Exception { db.close(); }

    @Test @DisplayName("NFR-02 V1 through V4 and ordered embedded lines survive a reload")
    void reload(@Autowired OrderRepository repo, @Autowired TestEntityManager em) {
        var first = new OrderLine("A", 3, BigDecimal.TEN, "EUR");
        var last = new OrderLine("B", 2, BigDecimal.ONE, "EUR");
        var order = repo.saveAndFlush(Order.create(UUID.randomUUID(), List.of(first, last), Instant.EPOCH));
        em.clear();
        var found = repo.findById(order.id()).orElseThrow();
        assertThat(found.lines()).extracting(OrderLine::sku).containsExactly("A","B");
        assertThat(found.total().amount()).isEqualByComparingTo("32.00");
    }
}
