package com.pragma.person.jpa;

import com.pragma.person.model.exception.AlreadyExistsException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.person.Person;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import(PersonRepositoryAdapter.class)
@Testcontainers
class PersonRepositoryAdapterIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    private static final Person PERSON = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");

    @Autowired
    private PersonRepositoryAdapter personRepositoryAdapter;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSavePersonAndReadItBackFromDatabase() {
        Person savedPerson = personRepositoryAdapter.save(PERSON);
        entityManager.flush();
        entityManager.clear();

        assertThat(savedPerson).isEqualTo(PERSON);
        assertThat(personRepositoryAdapter.findByIdentityDocument(PERSON.identityDocument())).contains(PERSON);
    }

    @Test
    void shouldReturnEmptyWhenIdentityDocumentIsNotSaved() {
        assertThat(personRepositoryAdapter.findByIdentityDocument("999")).isEmpty();
    }

    @Test
    void shouldThrowAlreadyExistsWhenIdentityDocumentIsAlreadySaved() {
        personRepositoryAdapter.save(PERSON);
        Person repeatedPerson = new Person(PERSON.identityDocument(), "Luis Diaz", "luis.diaz@mail.com");

        assertThatThrownBy(() -> personRepositoryAdapter.save(repeatedPerson))
                .isInstanceOf(AlreadyExistsException.class)
                .hasMessage(ErrorMessage.PERSON_ALREADY_EXISTS.format())
                .hasCauseInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldNotReportOtherDatabaseErrorsAsRepeatedPerson() {
        Person personWithTooLongName = new Person(PERSON.identityDocument(), "a".repeat(101), PERSON.email());

        assertThatThrownBy(() -> personRepositoryAdapter.save(personWithTooLongName))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void shouldAllowTwoPersonsWithTheSameEmail() {
        personRepositoryAdapter.save(PERSON);
        Person personWithSameEmail = new Person("1090123457", "Luis Diaz", PERSON.email());

        assertThat(personRepositoryAdapter.save(personWithSameEmail)).isEqualTo(personWithSameEmail);
    }
}
