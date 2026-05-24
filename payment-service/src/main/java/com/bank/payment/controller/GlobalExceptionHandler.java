package com.bank.payment.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.NoSuchElementException;

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> handleNotFound(NoSuchElementException ex) {
        return Map.of("error", "Not Found", "message", ex.getMessage() != null ? ex.getMessage() : "Resource not found");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> handleBadRequest(IllegalArgumentException ex) {
        return Map.of("error", "Bad Request", "message", ex.getMessage() != null ? ex.getMessage() : "Invalid request");
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    Map<String, String> handleBusinessRule(IllegalStateException ex) {
        return Map.of("error", "Unprocessable Entity", "message", ex.getMessage() != null ? ex.getMessage() : "Business rule violation");
    }

    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Map<String, String> handleRuntime(RuntimeException ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : "";
        if (msg.toLowerCase().contains("not found")) {
            return Map.of("error", "Not Found", "message", msg);
        }
        throw ex;
    }
}
