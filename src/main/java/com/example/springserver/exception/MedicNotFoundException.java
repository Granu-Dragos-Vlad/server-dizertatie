package com.example.springserver.exception;

public class MedicNotFoundException extends RuntimeException {
    public MedicNotFoundException(String message) {
        super(message);
    }
}
