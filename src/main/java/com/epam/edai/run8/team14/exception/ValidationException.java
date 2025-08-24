package com.epam.edai.run8.team14.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(List<String> errors) {
        super(String.join(", ", errors)); // Combine all errors into a single message for logs
        this.errors = errors;
    }

}