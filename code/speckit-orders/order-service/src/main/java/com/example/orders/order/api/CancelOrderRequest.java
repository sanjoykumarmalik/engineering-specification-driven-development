package com.example.orders.order.api;

import jakarta.validation.constraints.*;

public record CancelOrderRequest(@NotBlank @Size(max=500) @Pattern(regexp="[^\\x00]*") String reason) {}
