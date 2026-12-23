package com.example.orders.persistence;

import com.example.orders.domain.Order;
import java.util.UUID;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, UUID> {
    Page<Order> findByCustomerIdOrderByCreatedAtDescIdDesc(UUID customerId, Pageable page);
}
