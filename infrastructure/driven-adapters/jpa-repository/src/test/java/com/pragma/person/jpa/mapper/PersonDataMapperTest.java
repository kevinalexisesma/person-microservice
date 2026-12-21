package com.pragma.person.jpa.mapper;

import com.pragma.person.jpa.PersonData;
import com.pragma.person.model.person.Person;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersonDataMapperTest {

    @Test
    void shouldMapEveryFieldFromPersonToDataWithoutId() {
        Person person = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");

        PersonData personData = PersonDataMapper.toData(person);

        assertThat(personData).usingRecursiveComparison().ignoringFields("id").isEqualTo(person);
        assertThat(personData.getId()).isNull();
    }

    @Test
    void shouldMapEveryFieldFromDataToPerson() {
        PersonData personData = PersonData.builder()
                .id(1L)
                .identityDocument("1090123456")
                .name("Ana Perez")
                .email("ana.perez@mail.com")
                .build();

        Person person = PersonDataMapper.toDomain(personData);

        assertThat(person).isEqualTo(new Person("1090123456", "Ana Perez", "ana.perez@mail.com"));
    }
}
