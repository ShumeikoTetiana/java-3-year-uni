package com.gallery.exception;

public class CircuitOpenException extends RuntimeException {
    public CircuitOpenException(String message, Throwable cause) {
        super(message, cause);
    }
}
