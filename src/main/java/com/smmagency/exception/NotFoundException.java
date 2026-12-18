package com.smmagency.exception;

public class NotFoundException extends AppException {

    public NotFoundException(String entity, Long id) {
        super(entity + " with id " + id + " was not found");
    }
}
