package com.example.orders;

import com.example.orders.order.domain.*;
import com.example.orders.order.persistence.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    @Test void exactCentsAndClock() {
        var customers = mock(CustomerRepository.class);
        var orders = mock(OrderRepository.class);
        when(customers.existsById("C-100")).thenReturn(true);
        when(orders.save(any(Order.class))).thenAnswer(call -> call.getArgument(0));
        var service = new OrderService(customers, orders, Clock.fixed(Instant.EPOCH,ZoneOffset.UTC));
        var line = new OrderService.NewLine("A",3,new BigDecimal("0.10"));
        var result = service.place("C-100",List.of(line));
        assertEquals(new BigDecimal("0.30"),result.total());
        assertEquals(Instant.EPOCH,result.createdAt());
        assertThrows(OrderFailure.class, () -> service.place("C-100",List.of(line,line)));
        verify(orders,times(1)).save(any(Order.class));
    }
}
