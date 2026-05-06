package com.example.CRUD.exceptionHandler;

public class JwtServerException extends RuntimeException {
    public JwtServerException(String message) {
        super(message);
    }
}
