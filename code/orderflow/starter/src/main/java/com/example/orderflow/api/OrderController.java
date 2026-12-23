package com.example.orderflow.api;
import com.example.orderflow.model.*;

import com.example.orderflow.application.*;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) { this.service = service; }

    public record Request(@NotNull @Size(min = 1, max = 50)
                          List<@NotNull @Valid Line> lines) {}

    private String owner(Jwt jwt) {
        String sub = jwt.getSubject();
        if (sub == null || sub.isBlank()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return sub;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderView create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody Request body) {
        return service.place(owner(jwt), body.lines());
    }

    @GetMapping("/{id}")
    public OrderView get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return service.read(owner(jwt), id);
    }
}
