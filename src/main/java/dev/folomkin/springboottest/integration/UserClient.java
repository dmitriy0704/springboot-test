package dev.folomkin.springboottest.integration;

import dev.folomkin.springboottest.model.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class UserClient {

    private final RestClient restClient;

    public UserClient(@Value("${external.api.url}") String url) {
        this.restClient = RestClient.builder()
                .baseUrl(url)
                .build();
    }


    public User getUser(Long id) {
        return restClient.get()
                .uri("/users/{id}", id)
                .retrieve()
                .body(User.class);
    }
}