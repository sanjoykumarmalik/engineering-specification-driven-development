package com.example.orderflow.model;

import jakarta.validation.constraints.*;

public record Line(
    @NotNull @Pattern(regexp = "[A-Z0-9-]{1,32}") String sku,
    @NotNull @Min(1) @Max(1000) Integer quantity
) {}
