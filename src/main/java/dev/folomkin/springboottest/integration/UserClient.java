package dev.folomkin.springboottest.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class UserClient {

    private final RestClient restClient;

    public UserClient(RestClient.Builder builder,
                      @Value("${external.api.url}") String url) {
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    public UserDto getUser(String id) {
        return restClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .body(UserDto.class);
    }
}