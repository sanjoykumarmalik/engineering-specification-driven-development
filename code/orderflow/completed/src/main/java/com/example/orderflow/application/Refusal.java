package com.example.orderflow.application;

public class Refusal extends RuntimeException {
    public enum Reason { DUPLICATE, UNKNOWN, SHORTAGE, MISSING }
    public final Reason reason;
    public final String sku;

    public Refusal(Reason reason, String sku) {
        super(reason.name());
        this.reason = reason;
        this.sku = sku;
    }
}
