package com.pragma.person.jpa;

import com.pragma.person.jpa.mapper.PersonDataMapper;
import com.pragma.person.model.exception.AlreadyExistsException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;
import com.pragma.person.model.person.gateways.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PersonRepositoryAdapter implements PersonRepository {

    private static final String IDENTITY_DOCUMENT_UNIQUE_CONSTRAINT = "uk_persons_identity_document";

    private final PersonDataRepository personDataRepository;

    @Override
    public Person save(Person person) {
        try {
            PersonData savedPerson = personDataRepository.save(PersonDataMapper.toData(person));
            return PersonDataMapper.toDomain(savedPerson);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMessage().contains(IDENTITY_DOCUMENT_UNIQUE_CONSTRAINT)) {
                throw new AlreadyExistsException(ErrorMessage.PERSON_ALREADY_EXISTS.format(), exception);
            }
            throw exception;
        }
    }

    @Override
    public Optional<Person> findByIdentityDocument(String identityDocument) {
        return personDataRepository.findByIdentityDocument(identityDocument)
                .map(PersonDataMapper::toDomain);
    }
}
