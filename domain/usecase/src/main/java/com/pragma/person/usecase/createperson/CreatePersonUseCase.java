package com.pragma.person.usecase.createperson;

import com.pragma.person.model.exception.AlreadyExistsException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;
import com.pragma.person.model.person.gateways.PersonRepository;
import com.pragma.person.model.person.validator.PersonValidator;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreatePersonUseCase {

    private final PersonRepository personRepository;

    public Person createPerson(Person person) {
        PersonValidator.validate(person);
        if (personRepository.findByIdentityDocument(person.identityDocument()).isPresent()) {
            throw new AlreadyExistsException(ErrorMessage.PERSON_ALREADY_EXISTS.format());
        }
        return personRepository.save(person);
    }
}
