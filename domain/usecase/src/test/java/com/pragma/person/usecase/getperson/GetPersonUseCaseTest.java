package com.pragma.person.usecase.getperson;

import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.exception.NotFoundException;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetPersonUseCaseTest {

    private static final Person PERSON = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private GetPersonUseCase getPersonUseCase;

    @Test
    void shouldReturnPersonWhenItExists() {
        when(personRepository.findByIdentityDocument(PERSON.identityDocument())).thenReturn(Optional.of(PERSON));

        assertThat(getPersonUseCase.getPerson(PERSON.identityDocument())).isEqualTo(PERSON);
    }

    @Test
    void shouldFailWhenPersonDoesNotExist() {
        String identityDocument = PERSON.identityDocument();
        when(personRepository.findByIdentityDocument(identityDocument)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> getPersonUseCase.getPerson(identityDocument))
                .isInstanceOf(NotFoundException.class)
                .hasMessage(ErrorMessage.PERSON_NOT_FOUND.format());
    }
}
