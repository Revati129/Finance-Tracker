package com.finance.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception for application-specific errors.
 * Provides HTTP status code and message for the GlobalExceptionHandler.
 */
public class CustomException extends RuntimeException {

    private final HttpStatus status;

    public CustomException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public CustomException(String message) {
        super(message);
        this.status = HttpStatus.BAD_REQUEST;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
