package com.example.orders;

import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

class MissingOrder extends RuntimeException {}
class CancellationConflict extends RuntimeException {}

@RestControllerAdvice
class OrderErrors extends ResponseEntityExceptionHandler {
    @ExceptionHandler(MissingOrder.class)
    ProblemDetail missing() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, "Order not found.");
    }

    @ExceptionHandler({CancellationConflict.class, OptimisticLockingFailureException.class})
    ProblemDetail conflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Check current order status.");
    }
}
