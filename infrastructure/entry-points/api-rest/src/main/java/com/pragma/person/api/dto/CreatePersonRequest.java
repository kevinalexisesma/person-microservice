package com.pragma.person.api.dto;

import jakarta.validation.constraints.Size;

public record CreatePersonRequest(
        @Size(max = MAX_IDENTITY_DOCUMENT_LENGTH) String identityDocument,
        @Size(max = MAX_NAME_LENGTH) String name,
        @Size(max = MAX_EMAIL_LENGTH) String email
) {

    private static final int MAX_IDENTITY_DOCUMENT_LENGTH = 20;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_EMAIL_LENGTH = 100;
}
