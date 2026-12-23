package com.example.orderflow.api;

import com.example.orderflow.application.Refusal;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class OrderAdvice {
    @ExceptionHandler(Refusal.class)
    ProblemDetail refusal(Refusal failure) {
        HttpStatus status = switch (failure.reason) {
            case DUPLICATE -> HttpStatus.BAD_REQUEST;
            case UNKNOWN -> HttpStatus.UNPROCESSABLE_ENTITY;
            case SHORTAGE -> HttpStatus.CONFLICT;
            case MISSING -> HttpStatus.NOT_FOUND;
        };
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, failure.getMessage());
        if (failure.sku != null) body.setProperty("sku", failure.sku);
        return body;
    }
}
