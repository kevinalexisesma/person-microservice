package com.pragma.person.api.mapper;

import com.pragma.person.api.dto.CreatePersonRequest;
import com.pragma.person.api.dto.PersonResponse;
import com.pragma.person.model.person.Person;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersonRestMapperTest {

    @Test
    void shouldMapEveryRequestFieldToPerson() {
        CreatePersonRequest request = new CreatePersonRequest("1090123456", "Ana Perez", "ana.perez@mail.com");

        Person person = PersonRestMapper.toDomain(request);

        assertThat(person).isEqualTo(new Person("1090123456", "Ana Perez", "ana.perez@mail.com"));
    }

    @Test
    void shouldMapEveryPersonFieldToResponse() {
        Person person = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");

        PersonResponse response = PersonRestMapper.toResponse(person);

        assertThat(response).isEqualTo(new PersonResponse("1090123456", "Ana Perez", "ana.perez@mail.com"));
    }
}
