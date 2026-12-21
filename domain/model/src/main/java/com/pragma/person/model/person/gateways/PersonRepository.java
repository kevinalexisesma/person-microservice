package com.pragma.person.model.person.gateways;

import com.pragma.person.model.person.Person;

import java.util.Optional;

public interface PersonRepository {

    Person save(Person person);

    Optional<Person> findByIdentityDocument(String identityDocument);
}
