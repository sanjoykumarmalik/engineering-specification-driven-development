package com.example.orders.order.persistence;

import org.springframework.data.repository.Repository;

public interface CustomerRepository extends Repository<CustomerEntity, String> {
    boolean existsById(String id);
}
