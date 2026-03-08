package dev.folomkin.springboottest.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
@EnableWireMock
public class UserClientTestNew {

    @Autowired
    UserClient userClient;

    @Test
    void shouldReturnUser() {
        stubFor(get(urlPathEqualTo("/api/users/1"))
                .willReturn(okJson("""
                {
                  "id": 1,
                  "username": "John",
                  "email": "john@mail.com"
                }
                """)));
        User user = userClient.getUser(1L);
        assertEquals(1L, user.getId());
        assertEquals("John", user.getUsername());
        assertEquals("john@mail.com", user.getEmail());
    }

    @Test
    void shouldGetAllUsers() {
        stubFor(get(urlPathEqualTo("/api/users/getall"))
                .willReturn(okJson("""
                [
                  {"id":1,"username":"alice","email":"a@example.com"},
                  {"id":2,"username":"bob","email":"b@example.com"}
                ]
                """)));

        List<User> users = userClient.getAllUsers();
        assertEquals(2, users.size());
        assertEquals("alice", users.get(0).getUsername());
    }


    @Test
    void shouldCreateUser() {
        stubFor(post(urlPathEqualTo("/api/users/create"))
                .withRequestBody(containing("\"username\":\"newuser\""))
                .willReturn(created()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                    {"id":100,"username":"newuser","email":"new@example.com"}
                    """)));

        UserRequestDto dto = new UserRequestDto("newuser", "new@example.com");
        User created = userClient.createUser(dto);

        assertEquals(100L, created.getId());
        assertEquals("newuser", created.getUsername());
    }

    @Test
    void shouldDeleteUser() {
        Long userId = 42L;
        stubFor(delete(urlEqualTo("/api/users/" + userId))
                .willReturn(noContent()));
        userClient.deleteUser(userId);
        // если хотим проверить, что запрос был
        verify(deleteRequestedFor(urlEqualTo("/api/users/" + userId)));
    }

}