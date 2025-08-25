package com.saga.lock.exception;

public class LockConflictException extends RuntimeException {
    public LockConflictException(String message) {
        super(message);
    }

    public LockConflictException(String message, Throwable cause) {
        super(message, cause);
    }
}
