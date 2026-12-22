package com.pragma.person.model.person.validator;

import com.pragma.person.model.exception.DomainValidationException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PersonValidatorTest {

    private static final String IDENTITY_DOCUMENT = "1090123456";
    private static final String NAME = "Ana Perez";
    private static final String EMAIL = "ana.perez@mail.com";

    private static void assertInvalid(Person person, String expectedMessage) {
        assertThatThrownBy(() -> PersonValidator.validate(person))
                .isInstanceOf(DomainValidationException.class)
                .hasMessage(expectedMessage);
    }

    @Test
    void shouldAcceptValidPerson() {
        Person person = new Person(IDENTITY_DOCUMENT, NAME, EMAIL);

        assertThatCode(() -> PersonValidator.validate(person)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void shouldRejectMissingIdentityDocument(String identityDocument) {
        assertInvalid(new Person(identityDocument, NAME, EMAIL),
                ErrorMessage.REQUIRED_FIELD.format("identityDocument"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void shouldRejectMissingName(String name) {
        assertInvalid(new Person(IDENTITY_DOCUMENT, name, EMAIL), ErrorMessage.REQUIRED_FIELD.format("name"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "  "})
    void shouldRejectMissingEmail(String email) {
        assertInvalid(new Person(IDENTITY_DOCUMENT, NAME, email), ErrorMessage.REQUIRED_FIELD.format("email"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"10A90", "1090-123", "1090 123", "-1090"})
    void shouldRejectIdentityDocumentWithOtherCharactersThanNumbers(String identityDocument) {
        assertInvalid(new Person(identityDocument, NAME, EMAIL),
                ErrorMessage.IDENTITY_DOCUMENT_INVALID_FORMAT.format());
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana", "ana@mail", "@mail.com", "ana@mail.c", "ana perez@mail.com"})
    void shouldRejectInvalidEmail(String email) {
        assertInvalid(new Person(IDENTITY_DOCUMENT, NAME, email), ErrorMessage.EMAIL_INVALID_FORMAT.format());
    }
}
