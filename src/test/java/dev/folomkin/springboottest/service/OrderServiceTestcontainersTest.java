package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.OrderRepository;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers(disabledWithoutDocker = true)
class OrderServiceTestcontainersTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("springboot_test")
            .withUsername("postgres")
            .withPassword("postgres");

    @DynamicPropertySource
    static void postgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
        userRepository.deleteAll();
    }

    @DisplayName("Интеграционный тест: create сохраняет заказ в PostgreSQL (Testcontainers)")
    @Test
    void create_shouldPersistOrderInPostgresContainer() {
        User user = userRepository.save(new User("tc-user", "tc-user@mail.com"));
        OrderRequestDto request = new OrderRequestDto(
                user.getId(),
                "Testcontainers Book",
                BigDecimal.valueOf(99.99)
        );

        OrderResponseDto created = orderService.create(request);

        assertNotNull(created.id());
        assertEquals(user.getId(), created.userId());
        assertEquals("Testcontainers Book", created.bookTitle());
        assertEquals(BigDecimal.valueOf(99.99), created.totalAmount());

        Order persisted = orderRepository.findById(created.id()).orElseThrow();
        assertEquals(user.getId(), persisted.getUser().getId());
        assertEquals("Testcontainers Book", persisted.getBookTitle());
        assertEquals(BigDecimal.valueOf(99.99), persisted.getTotalAmount());
    }
}
