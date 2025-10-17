package com.example.templateerp.exceptions;

import java.util.Map;

public class PayrollValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public PayrollValidationException(String message, Map<String, String> errors) {
        super(message);
        this.errors = errors;
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}