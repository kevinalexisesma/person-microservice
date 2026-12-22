package com.pragma.person.usecase.createperson;

import com.pragma.person.model.exception.AlreadyExistsException;
import com.pragma.person.model.exception.DomainValidationException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;
import com.pragma.person.model.person.gateways.PersonRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreatePersonUseCaseTest {

    private static final Person PERSON = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private CreatePersonUseCase createPersonUseCase;

    @Test
    void shouldSavePersonWhenIdentityDocumentIsNotRegistered() {
        when(personRepository.findByIdentityDocument(PERSON.identityDocument())).thenReturn(Optional.empty());
        when(personRepository.save(PERSON)).thenReturn(PERSON);

        assertThat(createPersonUseCase.createPerson(PERSON)).isEqualTo(PERSON);
    }

    @Test
    void shouldRejectPersonWhenIdentityDocumentIsAlreadyRegistered() {
        when(personRepository.findByIdentityDocument(PERSON.identityDocument())).thenReturn(Optional.of(PERSON));

        assertThatThrownBy(() -> createPersonUseCase.createPerson(PERSON))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.PERSON_ALREADY_EXISTS.format());
        verify(personRepository, never()).save(any());
    }

    @Test
    void shouldNotQueryRepositoryWhenPersonIsInvalid() {
        Person invalidPerson = new Person("1090123456", "Ana Perez", "invalid-email");

        assertThatThrownBy(() -> createPersonUseCase.createPerson(invalidPerson))
                .isInstanceOf(DomainValidationException.class);
        verifyNoInteractions(personRepository);
    }
}
