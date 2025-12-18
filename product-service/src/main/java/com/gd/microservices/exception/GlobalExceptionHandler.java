package com.gd.microservices.exception;

import feign.RetryableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Catches the custom exception from fallback method.
     */
    @ExceptionHandler(RetryableException.class)
    public ResponseEntity<String> handleServiceUnavailable(
            RetryableException ex, WebRequest request) {

        return new ResponseEntity<>("Inventory service is temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE);
    }

    /**
     * Catches when the circuit is OPEN and a call is attempted.
     * (CallNotPermittedException)
     */
    @ExceptionHandler(io.github.resilience4j.circuitbreaker.CallNotPermittedException.class)
    public ResponseEntity<String> handleCircuitBreakerOpen(
            io.github.resilience4j.circuitbreaker.CallNotPermittedException ex, WebRequest request) {

        return new ResponseEntity<>("Inventory service is unavailable. Circuit breaker is open.", HttpStatus.SERVICE_UNAVAILABLE);
    }
}
