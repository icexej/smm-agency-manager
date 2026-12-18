package com.smmagency.exception;

public class AuthenticationFailedException extends AppException {

    public AuthenticationFailedException() {
        super("Invalid email or password");
    }
}
