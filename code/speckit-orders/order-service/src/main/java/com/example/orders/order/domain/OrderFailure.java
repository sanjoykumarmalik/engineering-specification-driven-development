package com.example.orders.order.domain;

public class OrderFailure extends RuntimeException {
    public enum Cause { UNKNOWN_CUSTOMER, DUPLICATE_SKU, TOTAL_OVERFLOW, MISSING_ORDER, SHIPPED }
    public final Cause reason;

    public OrderFailure(Cause reason) {
        super(reason.name());
        this.reason = reason;
    }
}
