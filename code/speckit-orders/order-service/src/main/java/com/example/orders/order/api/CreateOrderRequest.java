package com.example.orders.order.api;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record CreateOrderRequest(
        @NotNull @Pattern(regexp="[A-Z0-9-]{1,20}") String customerId,
        @NotEmpty @Size(max=50) List<@NotNull @Valid Item> items) {
    public record Item(@NotNull @Pattern(regexp="[A-Z0-9-]{1,40}") String sku,
                       @NotNull @Positive Integer quantity,
                       @NotNull @Positive @Digits(integer=17,fraction=2) BigDecimal unitPrice) {}
}
