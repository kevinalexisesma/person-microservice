package com.pragma.person.model.exception;

public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super(message);
    }
}
