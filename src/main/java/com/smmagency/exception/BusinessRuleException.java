package com.smmagency.exception;

/** Thrown when an operation is not allowed by the agency's business rules. */
public class BusinessRuleException extends AppException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
