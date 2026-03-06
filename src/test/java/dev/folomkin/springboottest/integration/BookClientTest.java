package dev.folomkin.springboottest.integration;

import com.github.tomakehurst.wiremock.WireMockServer;
import dev.folomkin.springboottest.model.repository.OrderRepository;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@SpringBootTest
public class BookClientTest {

    @Autowired
    private BookClient bookClient;


    @Test
    void shouldReturnBook() {
        stubFor(get(urlPathEqualTo("/books/1"))
                .willReturn(okJson("""
                        {
                          "id": 1,
                          "title": "Clean Code"
                        }
                        """)));

        BookDto book = bookClient.getBook(1L);
        assertEquals("Clean Code", book.title());
    }
}
