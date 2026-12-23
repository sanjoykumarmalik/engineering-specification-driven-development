package com.example.orders.order.persistence;

import jakarta.persistence.*;

@Entity
@Table(name="customer")
public class CustomerEntity {
    @Id private String id;
    private String name;
    protected CustomerEntity() {}
}
