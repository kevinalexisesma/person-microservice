package com.pragma.person.jpa.mapper;

import com.pragma.person.jpa.PersonData;
import com.pragma.person.model.person.Person;

public final class PersonDataMapper {

    private PersonDataMapper() {}

    public static PersonData toData(Person person) {
        return PersonData.builder()
                .identityDocument(person.identityDocument())
                .name(person.name())
                .email(person.email())
                .build();
    }

    public static Person toDomain(PersonData personData) {
        return new Person(
                personData.getIdentityDocument(),
                personData.getName(),
                personData.getEmail()
        );
    }
}
