package com.pragma.person;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        useMainMethod = SpringBootTest.UseMainMethod.ALWAYS
)
@Testcontainers
class PersonApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17");

    private static final String PERSONS_PATH = "/api/v1/persons";
    private static final int SIMULTANEOUS_REQUESTS = 8;

    @LocalServerPort
    private int port;

    private RestTestClient client;

    private static String personJson(String identityDocument) {
        return """
                {"identityDocument": "%s", "name": "Ana Perez", "email": "ana.perez@mail.com"}
                """.formatted(identityDocument);
    }

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private RestTestClient.ResponseSpec postPerson(String identityDocument) {
        return client.post()
                .uri(PERSONS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .body(personJson(identityDocument))
                .exchange();
    }

    @Test
    void shouldCreatePersonAndGetItBack() {
        postPerson("1090123456").expectStatus().isCreated();

        client.get()
                .uri(PERSONS_PATH + "/1090123456")
                .exchange()
                .expectStatus().isOk()
                .expectBody().json(personJson("1090123456"));
    }

    @Test
    void shouldCreatePersonOnlyOnceWhenRequestsAreSimultaneous() {
        List<CompletableFuture<Integer>> requests = IntStream.range(0, SIMULTANEOUS_REQUESTS)
                .mapToObj(_ -> CompletableFuture.supplyAsync(
                        () -> postPerson("1090123457").returnResult(Void.class).getStatus().value()))
                .toList();

        List<Integer> statuses = requests.stream().map(CompletableFuture::join).toList();

        assertThat(statuses)
                .containsOnly(HttpStatus.CREATED.value(), HttpStatus.CONFLICT.value())
                .containsOnlyOnce(HttpStatus.CREATED.value());
    }
}
