package com.pragma.person.api;

import com.pragma.person.api.error.GlobalExceptionHandler;
import com.pragma.person.model.exception.AlreadyExistsException;
import com.pragma.person.model.exception.DomainValidationException;
import com.pragma.person.model.exception.ErrorMessage;
import com.pragma.person.model.exception.NotFoundException;
import com.pragma.person.model.person.Person;
import com.pragma.person.usecase.createperson.CreatePersonUseCase;
import com.pragma.person.usecase.getperson.GetPersonUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PersonControllerTest {

    private static final String PERSONS_PATH = "/api/v1/persons";
    private static final String PERSON_PATH = PERSONS_PATH + "/1090123456";
    private static final Person PERSON = new Person("1090123456", "Ana Perez", "ana.perez@mail.com");
    private static final String PERSON_JSON = """
            {"identityDocument": "1090123456", "name": "Ana Perez", "email": "ana.perez@mail.com"}
            """;

    @Mock
    private CreatePersonUseCase createPersonUseCase;

    @Mock
    private GetPersonUseCase getPersonUseCase;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PersonController(createPersonUseCase, getPersonUseCase))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private ResultActions postPerson(String body) throws Exception {
        return mockMvc.perform(post(PERSONS_PATH).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void shouldReturnCreatedPerson() throws Exception {
        when(createPersonUseCase.createPerson(PERSON)).thenReturn(PERSON);

        postPerson(PERSON_JSON)
                .andExpect(status().isCreated())
                .andExpect(content().json(PERSON_JSON));
    }

    @Test
    void shouldReturnBadRequestWhenDomainRejectsPerson() throws Exception {
        String message = ErrorMessage.EMAIL_INVALID_FORMAT.format();
        when(createPersonUseCase.createPerson(PERSON)).thenThrow(new DomainValidationException(message));

        postPerson(PERSON_JSON)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnEveryFieldThatExceedsItsMaximumLength() throws Exception {
        String body = """
                {"identityDocument": "%s", "name": "%s", "email": "%s"}
                """.formatted("1".repeat(21), "a".repeat(101), "e".repeat(101));

        postPerson(body)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("email must not exceed 100 characters, "
                        + "identityDocument must not exceed 20 characters, "
                        + "name must not exceed 100 characters"));
        verifyNoInteractions(createPersonUseCase);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "null", "{", "[]"})
    void shouldReturnBadRequestWhenBodyIsMalformed(String body) throws Exception {
        postPerson(body)
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON));
        verifyNoInteractions(createPersonUseCase);
    }

    @Test
    void shouldReturnConflictWhenPersonAlreadyExists() throws Exception {
        String message = ErrorMessage.PERSON_ALREADY_EXISTS.format();
        when(createPersonUseCase.createPerson(PERSON)).thenThrow(new AlreadyExistsException(message));

        postPerson(PERSON_JSON)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldReturnPersonByIdentityDocument() throws Exception {
        when(getPersonUseCase.getPerson(PERSON.identityDocument())).thenReturn(PERSON);

        mockMvc.perform(get(PERSON_PATH))
                .andExpect(status().isOk())
                .andExpect(content().json(PERSON_JSON));
    }

    @Test
    void shouldReturnNotFoundWhenPersonDoesNotExist() throws Exception {
        String message = ErrorMessage.PERSON_NOT_FOUND.format();
        when(getPersonUseCase.getPerson(PERSON.identityDocument())).thenThrow(new NotFoundException(message));

        mockMvc.perform(get(PERSON_PATH))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(message));
    }

    @Test
    void shouldHideInternalDetailsWhenErrorIsUnexpected() throws Exception {
        when(getPersonUseCase.getPerson(PERSON.identityDocument()))
                .thenThrow(new IllegalStateException("password=secret"));

        mockMvc.perform(get(PERSON_PATH))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("An unexpected error occurred"));
    }
}
