package com.eloquent.exceptions;

public class EloquentException extends RuntimeException {

    public EloquentException(String message) {
        super(message);
    }

    public EloquentException(String message, Throwable cause) {
        super(message, cause);
    }
}
