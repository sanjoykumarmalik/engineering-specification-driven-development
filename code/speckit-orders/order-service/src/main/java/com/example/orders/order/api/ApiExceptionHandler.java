package com.example.orders.order.api;

import com.example.orders.order.domain.OrderFailure;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@org.springframework.core.annotation.Order(0)
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    private ProblemDetail problem(int status, String code) {
        var body = ProblemDetail.forStatusAndDetail(HttpStatusCode.valueOf(status),code);
        body.setType(java.net.URI.create("https://example.com/problems/" + code));
        return body;
    }

    @ExceptionHandler(OrderFailure.class)
    public ProblemDetail refused(OrderFailure failure) {
        int status = switch (failure.reason) {
            case UNKNOWN_CUSTOMER, DUPLICATE_SKU, TOTAL_OVERFLOW -> 422;
            case MISSING_ORDER -> 404;
            case SHIPPED -> 409;
        };
        return problem(status,failure.reason.name());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ProblemDetail stale() {
        return problem(409,"STALE_ORDER");
    }
}
