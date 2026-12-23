package com.example.orders.domain;

import jakarta.persistence.Embeddable;
import java.math.BigDecimal;
import java.util.Currency;

@Embeddable
public class OrderLine {
    private String sku;
    private int quantity;
    private BigDecimal unitPrice;
    private String currency;

    protected OrderLine() {}

    public OrderLine(String sku, int quantity, BigDecimal price, String currency) {
        if (sku == null || !sku.matches("[A-Z0-9-]{1,32}") || quantity < 1 || quantity > 1000
                || price == null || price.signum() < 0 || price.compareTo(new BigDecimal("100000000")) >= 0
                || currency == null || !currency.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Invalid line");
        }
        var money = new Money(price, Currency.getInstance(currency));
        this.sku = sku;
        this.quantity = quantity;
        this.unitPrice = money.amount();
        this.currency = currency;
    }

    public String sku() { return sku; }
    public int quantity() { return quantity; }
    public Money price() { return new Money(unitPrice, Currency.getInstance(currency)); }
    public Money total() { return price().times(quantity); }
}
