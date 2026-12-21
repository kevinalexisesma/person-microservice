package com.pragma.person.model.exception;

public class AlreadyExistsException extends DomainException {

    public AlreadyExistsException(String message) {
        super(message);
    }

    public AlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}
