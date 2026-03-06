package dev.folomkin.springboottest.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;


@SpringBootTest
@EnableWireMock
public class UserClientTest {

    @Autowired
    UserClient userClient;

    static WireMockServer wireMockServer;

    @Autowired
    UserRepository userRepository;

    // Подставляем URL WireMock в бин
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        wireMockServer = new WireMockServer(0); // случайный порт
        wireMockServer.start();
        registry.add("external.api.url", wireMockServer::baseUrl);
    }

    @AfterAll
    static void stopServer() {
        wireMockServer.stop();
    }

    @BeforeEach
    void setupData() {
//         Пример данных в тестовой БД H2
        userRepository.save(new User("Alice", "alice@mail.com"));
    }

    @Test
    void testRestClientWithWireMock() {
        wireMockServer.stubFor(get(urlEqualTo("/api/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                    {
                                      "id":"1",
                                      "username":"John",
                                      "email":"john@mail.com"
                                    }
                                """)));

        // REST client проверка
        User user = userClient.getUser(1L);
        Assertions.assertEquals(1L, user.getId());
        Assertions.assertEquals("John", user.getUsername());
        Assertions.assertEquals("john@mail.com", user.getEmail());

        wireMockServer.verify(getRequestedFor(urlEqualTo("/api/users/1")));

        // Проверка данных в H2
        User person = userRepository.findById(1L).orElseThrow();
        Assertions.assertEquals("Alice", person.getUsername());
    }
}