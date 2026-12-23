package com.example.orders.api.dto;

import com.example.orders.domain.OrderLine;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;

public record CreateOrder(@NotNull UUID customerId,
                          @NotNull @Size(min=1, max=50) List<@NotNull @Valid Item> lines) {
    public record Item(@NotNull @Pattern(regexp="[A-Z0-9-]{1,32}") String sku,
                       @NotNull @Min(1) @Max(1000) Integer quantity,
                       @NotNull @DecimalMin("0") @Digits(integer=8, fraction=4) BigDecimal unitPrice,
                       @NotNull @Pattern(regexp="[A-Z]{3}") String currency) {
        public OrderLine domain() { return new OrderLine(sku, quantity, unitPrice, currency); }
    }
}
