package com.smmagency.web;

import com.smmagency.exception.AppException;
import com.smmagency.exception.ValidationException;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;

import java.util.List;

/** Helpers for showing service-layer errors on HTML forms. */
public final class FormErrors {

    private FormErrors() {
    }

    /** Turns type-conversion errors (e.g. "abc" in a number field) into a ValidationException. */
    public static void check(BindingResult binding) {
        if (binding.hasErrors()) {
            throw new ValidationException(binding.getFieldErrors().stream()
                    .map(error -> "Invalid value for '" + error.getField() + "'")
                    .toList());
        }
    }

    public static void addTo(Model model, AppException ex) {
        model.addAttribute("errors", ex instanceof ValidationException v ? v.getErrors() : List.of(ex.getMessage()));
    }
}
