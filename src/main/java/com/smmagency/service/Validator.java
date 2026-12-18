package com.smmagency.service;

import com.smmagency.exception.ValidationException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Small helper that collects validation errors and throws them all at once. */
class Validator {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private final List<String> errors = new ArrayList<>();

    Validator notBlank(String value, String field) {
        if (value == null || value.isBlank()) {
            errors.add(field + " is required");
        }
        return this;
    }

    Validator maxLength(String value, int max, String field) {
        if (value != null && value.length() > max) {
            errors.add(field + " must be at most " + max + " characters");
        }
        return this;
    }

    Validator email(String value) {
        if (value != null && !value.isBlank() && !EMAIL.matcher(value.trim()).matches()) {
            errors.add("Email has an invalid format");
        }
        return this;
    }

    Validator positive(double value, String field) {
        if (value <= 0) {
            errors.add(field + " must be greater than 0");
        }
        return this;
    }

    Validator notNegative(double value, String field) {
        if (value < 0) {
            errors.add(field + " cannot be negative");
        }
        return this;
    }

    Validator check(boolean condition, String message) {
        if (!condition) {
            errors.add(message);
        }
        return this;
    }

    void throwIfInvalid() {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
