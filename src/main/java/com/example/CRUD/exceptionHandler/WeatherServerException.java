package com.example.CRUD.exceptionHandler;

public class WeatherServerException extends RuntimeException {
    public WeatherServerException(String message) {
        super(message);
    }
}
