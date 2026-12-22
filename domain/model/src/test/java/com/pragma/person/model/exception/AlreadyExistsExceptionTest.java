package com.pragma.person.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AlreadyExistsExceptionTest {

    private static final String MESSAGE = "already exists";

    @Test
    void shouldKeepMessage() {
        assertThat(new AlreadyExistsException(MESSAGE)).hasMessage(MESSAGE).hasNoCause();
    }

    @Test
    void shouldKeepMessageAndCause() {
        Throwable cause = new IllegalStateException();

        assertThat(new AlreadyExistsException(MESSAGE, cause)).hasMessage(MESSAGE).hasCause(cause);
    }
}
