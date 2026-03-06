package dev.folomkin.springboottest.integration;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import dev.folomkin.springboottest.integration.UserClient;
import dev.folomkin.springboottest.integration.UserDto;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import com.github.tomakehurst.wiremock.WireMockServer;

@SpringBootTest(
        properties = {
                "spring.autoconfigure.exclude=" +
                        "org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration," +
                        "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration"
        }
)
public class UserClientTest {

    static WireMockServer wireMockServer;

    @Autowired
    UserClient userClient;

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

    @Test
    void shouldReturnUser() {

        wireMockServer.stubFor(get(urlEqualTo("/users/1"))
                .willReturn(aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                            {
                              "id":"1",
                              "name":"John"
                            }
                        """)));

        UserDto user = userClient.getUser("1");

        Assertions.assertEquals("1", user.id());
        Assertions.assertEquals("John", user.name());

        // Проверяем, что WireMock получил запрос
        wireMockServer.verify(getRequestedFor(urlEqualTo("/users/1")));
    }
}