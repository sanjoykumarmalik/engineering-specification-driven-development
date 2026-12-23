package com.example.orderflow.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Stock {
    @Id private String sku;
    private int available;
    private boolean active;

    protected Stock() {}

    public boolean active() { return active; }

    public boolean reserve(int quantity) {
        if (quantity < 1) throw new IllegalArgumentException("Quantity must be positive");
        if (available < quantity) return false;
        available -= quantity;
        return true;
    }
}
