package dev.folomkin.springboottest.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

@SpringBootTest
@EnableWireMock(
        @ConfigureWireMock(
                name = "user-api",
                baseUrlProperties = "external.api.url"   // ← прямо указываем, какое свойство переопределять
        )
)
public class UserClientTestNew {

    @Autowired
    UserClient userClient;

    @Value("${external.api.url}")
    private String actualBaseUrl;

    @Test
    void debugBaseUrl() {
        System.out.println("Base URL в тесте = " + actualBaseUrl);
    }

    @Test
    void shouldReturnUser() {
        stubFor(get(urlPathEqualTo("/users/1"))
                .willReturn(okJson("""
                {
                  "id": 1,
                  "username": "John",
                  "email": "john@mail.com"
                }
                """)));

        User user = userClient.getUser(1L);

        Assertions.assertEquals(1L, user.getId());
        Assertions.assertEquals("John", user.getUsername());
        Assertions.assertEquals("john@mail.com", user.getEmail());
    }
}