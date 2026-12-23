package com.example.orders;

import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

record Item(@NotNull @Pattern(regexp = "[A-Z0-9]{1,32}") String sku,
            @NotNull @Min(1) @Max(999) Integer quantity) {}

record CreateOrder(@NotNull @Pattern(regexp = "[A-Z0-9]{1,32}") String customerId,
                   @NotNull @Size(min = 1, max = 50) List<@NotNull @Valid Item> lines) {}

record Cancellation(@NotBlank @Size(max = 500) @Pattern(regexp = "[^\\x00]*") String reason) {}

@com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
record OrderView(UUID id, String customerId, String status, List<Item> lines,
                 String reason, java.time.Instant cancelledAt) {}

@RestController
@RequestMapping("/orders")
class OrderController {
    private final OrderService service;

    OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView place(@Valid @RequestBody CreateOrder request) {
        return service.place(request);
    }

    @PostMapping("/{id}/cancel")
    public OrderView cancel(@PathVariable UUID id, @Valid @RequestBody Cancellation request) {
        return service.cancel(id, request.reason());
    }

    @GetMapping
    public List<OrderView> list(@RequestParam @Pattern(regexp = "[A-Z0-9]{1,32}") String customerId) {
        return service.list(customerId);
    }
}
