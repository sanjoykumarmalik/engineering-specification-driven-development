package com.example.orders;

import com.example.orders.domain.Order;
import com.example.orders.domain.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class MoneyTest {
    private final Currency eur = Currency.getInstance("EUR");

    @Test @DisplayName("ORD-01 round unit prices before multiplication")
    void rounding() {
        assertThat(new Money(new BigDecimal("10.005"), eur).amount()).isEqualByComparingTo("10.00");
        assertThat(new Money(new BigDecimal("10.015"), eur).times(2).amount()).isEqualByComparingTo("20.04");
        assertThat(Money.zero(eur).amount()).isEqualByComparingTo("0.00");
        assertThatThrownBy(() -> Money.zero(eur).plus(Money.zero(Currency.getInstance("USD"))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test @DisplayName("ORD-01 require one to fifty lines")
    void limits() {
        var line = new OrderLine("SKU-1", 2, new BigDecimal("9.99"), "EUR");
        var id = UUID.randomUUID();
        for (int size : List.of(0, 51)) {
            assertThatThrownBy(() -> Order.create(id, Collections.nCopies(size, line), Instant.EPOCH))
                    .isInstanceOf(IllegalArgumentException.class);
        }
        assertThat(Order.create(id, Collections.nCopies(50, line), Instant.EPOCH).total().amount())
                .isEqualByComparingTo("999.00");
    }
}
