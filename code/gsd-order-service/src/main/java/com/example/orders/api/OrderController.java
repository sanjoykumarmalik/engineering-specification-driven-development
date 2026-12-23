package com.example.orders.api;

import com.example.orders.api.dto.*;
import com.example.orders.application.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orders;
    public OrderController(OrderService orders) { this.orders = orders; }

    @PostMapping
    public ResponseEntity<Receipt> create(@Valid @RequestBody CreateOrder request,
            @RequestHeader(value="Idempotency-Key", required=false) UUID key) {
        var receipt = orders.place(request, key);
        return ResponseEntity.created(URI.create("/api/orders/" + receipt.id())).body(receipt);
    }

    @GetMapping("/{id}")
    public Receipt find(@PathVariable UUID id) { return orders.get(id); }

    @PostMapping("/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID id) { orders.cancel(id); }

    @GetMapping
    public OrderService.Results list(@RequestParam UUID customerId,
            @RequestParam(defaultValue="0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue="20") @Min(1) @Max(100) int size) {
        return orders.list(customerId, page, size);
    }
}
