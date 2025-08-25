package com.saga.lock.exception;

public class HoldQuantityException extends RuntimeException{
    public HoldQuantityException(String message) {
        super(message);
    }

    public HoldQuantityException(String message, Throwable cause) {
        super(message, cause);
    }
}
