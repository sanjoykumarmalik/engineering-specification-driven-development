package com.example.orders;

import java.util.*;
import org.springframework.data.jpa.repository.JpaRepository;

interface OrderRepository extends JpaRepository<PurchaseOrder, UUID> {
    List<PurchaseOrder> findByCustomerIdOrderByIdAsc(String customerId);
}
