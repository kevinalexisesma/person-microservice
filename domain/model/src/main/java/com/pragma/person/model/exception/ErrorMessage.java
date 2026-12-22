package com.pragma.person.model.exception;

public enum ErrorMessage {

    REQUIRED_FIELD("%s is required"),
    IDENTITY_DOCUMENT_INVALID_FORMAT("The identity document must contain only numbers"),
    EMAIL_INVALID_FORMAT("The email format is invalid"),
    PERSON_ALREADY_EXISTS("This identity document is already registered"),
    PERSON_NOT_FOUND("Person not found");

    private final String template;

    ErrorMessage(String template) {
        this.template = template;
    }

    public String format(Object... args) {
        return String.format(template, args);
    }
}
