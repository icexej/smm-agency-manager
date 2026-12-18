package com.smmagency.exception;

/** Base class of all business exceptions thrown by the service layer. */
public abstract class AppException extends RuntimeException {

    protected AppException(String message) {
        super(message);
    }
}
