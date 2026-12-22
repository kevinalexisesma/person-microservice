package com.pragma.person.api.mapper;

import com.pragma.person.api.dto.CreatePersonRequest;
import com.pragma.person.api.dto.PersonResponse;
import com.pragma.person.model.person.Person;

public final class PersonRestMapper {

    private PersonRestMapper() {}

    public static Person toDomain(CreatePersonRequest request) {
        return new Person(request.identityDocument(), request.name(), request.email());
    }

    public static PersonResponse toResponse(Person person) {
        return new PersonResponse(person.identityDocument(), person.name(), person.email());
    }
}
