package com.pragma.person.api.dto;

public record PersonResponse(
        String identityDocument,
        String name,
        String email
) {
}
