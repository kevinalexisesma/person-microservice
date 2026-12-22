package com.pragma.person.model.exception;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NotFoundExceptionTest {

    @Test
    void shouldKeepMessage() {
        String message = ErrorMessage.PERSON_NOT_FOUND.format();

        assertThat(new NotFoundException(message)).hasMessage(message);
    }
}
