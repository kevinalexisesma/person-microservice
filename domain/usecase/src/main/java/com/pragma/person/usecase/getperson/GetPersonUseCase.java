package com.pragma.person.usecase.getperson;

import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.exception.NotFoundException;
import com.pragma.person.model.person.Person;
import com.pragma.person.model.person.gateways.PersonRepository;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class GetPersonUseCase {

    private final PersonRepository personRepository;

    public Person getPerson(String identityDocument) {
        return personRepository.findByIdentityDocument(identityDocument)
                .orElseThrow(() -> new NotFoundException(ErrorMessage.PERSON_NOT_FOUND.format()));
    }
}
