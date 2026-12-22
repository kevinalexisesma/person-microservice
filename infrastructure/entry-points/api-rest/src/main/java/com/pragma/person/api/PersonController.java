package com.pragma.person.api;

import com.pragma.person.api.dto.CreatePersonRequest;
import com.pragma.person.api.dto.PersonResponse;
import com.pragma.person.api.mapper.PersonRestMapper;
import com.pragma.person.model.person.Person;
import com.pragma.person.usecase.createperson.CreatePersonUseCase;
import com.pragma.person.usecase.getperson.GetPersonUseCase;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/persons")
@RequiredArgsConstructor
public class PersonController {

    private final CreatePersonUseCase createPersonUseCase;
    private final GetPersonUseCase getPersonUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PersonResponse createPerson(@Valid @RequestBody CreatePersonRequest request) {
        Person savedPerson = createPersonUseCase.createPerson(PersonRestMapper.toDomain(request));
        return PersonRestMapper.toResponse(savedPerson);
    }

    @GetMapping("/{identityDocument}")
    public PersonResponse getPerson(@PathVariable("identityDocument") String identityDocument) {
        return PersonRestMapper.toResponse(getPersonUseCase.getPerson(identityDocument));
    }
}
