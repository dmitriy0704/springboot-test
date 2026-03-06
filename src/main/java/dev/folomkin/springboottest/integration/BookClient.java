package dev.folomkin.springboottest.integration;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BookClient {

    private final RestClient restClient;

    public BookClient(
            RestClient.Builder builder) {   // ← WireMock сам создаст это свойство
        this.restClient =
                builder
                        .baseUrl("http://localhost:8081")
                        .build();
    }

    public BookDto getBook(Long id) {
        return restClient.get()
                .uri("/books/{id}", id)   // или .uri(uriBuilder -> uriBuilder.path("/books/{id}").build(id))
                .retrieve()
                .body(BookDto.class);
    }
}
