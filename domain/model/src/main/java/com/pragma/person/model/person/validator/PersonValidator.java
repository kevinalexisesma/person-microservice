package com.pragma.person.model.person.validator;

import com.pragma.person.model.exception.DomainValidationException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;

import java.util.regex.Pattern;

public final class PersonValidator {

    private static final Pattern IDENTITY_DOCUMENT_PATTERN = Pattern.compile("^\\d+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    private PersonValidator() {}

    public static void validate(Person person) {
        validateRequired("identityDocument", person.identityDocument());
        validateRequired("name", person.name());
        validateRequired("email", person.email());

        validateFormat(IDENTITY_DOCUMENT_PATTERN, person.identityDocument(),
                ErrorMessage.IDENTITY_DOCUMENT_INVALID_FORMAT);
        validateFormat(EMAIL_PATTERN, person.email(), ErrorMessage.EMAIL_INVALID_FORMAT);
    }

    private static void validateRequired(String fieldName, String value) {
        if (value == null || value.isBlank()) {
            throw new DomainValidationException(ErrorMessage.REQUIRED_FIELD.format(fieldName));
        }
    }

    private static void validateFormat(Pattern pattern, String value, ErrorMessage errorMessage) {
        if (!pattern.matcher(value).matches()) {
            throw new DomainValidationException(errorMessage.format());
        }
    }
}
