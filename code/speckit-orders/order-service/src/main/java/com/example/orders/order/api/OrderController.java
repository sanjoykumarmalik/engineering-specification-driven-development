package com.example.orders.order.api;

import com.example.orders.order.domain.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @PostMapping("/orders")
    public ResponseEntity<OrderView> create(@Valid @RequestBody CreateOrderRequest request) {
        var items = request.items().stream()
                .map(i -> new OrderService.NewLine(i.sku(), i.quantity(), i.unitPrice())).toList();
        var receipt = service.place(request.customerId(), items);
        return ResponseEntity.created(URI.create("/api/orders/" + receipt.id())).body(receipt);
    }

    @GetMapping("/orders/{id}")
    public OrderView get(@PathVariable UUID id) { return service.get(id); }

    @GetMapping("/customers/{customerId}/orders")
    public OrderService.History list(@PathVariable @Pattern(regexp="[A-Z0-9-]{1,20}") String customerId,
            @RequestParam(defaultValue="0") @Min(0) @Max(1000000) int page,
            @RequestParam(defaultValue="20") @Min(1) @Max(100) int size) {
        return service.list(customerId,page,size);
    }

    @PostMapping("/orders/{id}/cancel")
    public OrderView cancel(@PathVariable UUID id, @Valid @RequestBody CancelOrderRequest request) {
        return service.cancel(id,request.reason());
    }
}
