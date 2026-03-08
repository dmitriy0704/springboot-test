package dev.folomkin.springboottest.testcontainers_tests;


import dev.folomkin.springboottest.exception.OrderNotFoundException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.OrderRepository;
import dev.folomkin.springboottest.model.repository.UserRepository;
import dev.folomkin.springboottest.service.OrderService;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ValidationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class OrderServiceTest {


    @Container
    @ServiceConnection  // Spring Boot 3.1+ магия
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");


    @Autowired
    OrderService orderService;

    @Autowired
    OrderRepository orderRepository;
    @Autowired
    private UserRepository userRepository;


    @DisplayName("Получение всех заказов")
    @Test
    void getAllOrders_shouldReturnMappedDtos() {
        User u1 = userRepository.save(new User("alice", "alice@example.com"));
        User u2 = userRepository.save(new User("bob", "bob@example.com"));

        BigDecimal three = new BigDecimal("3.00").stripTrailingZeros();
        BigDecimal four = new BigDecimal("4.00").stripTrailingZeros();

        Order o1 = new Order(u1, "Kotlin in Action 2", three);
        Order o2 = new Order(u2, "Kotlin illustrated", four);

        orderRepository.saveAll(List.of(o1, o2));
        List<OrderResponseDto> dtos = orderService.getAllOrders();

        assertThat(dtos)
                .hasSize(2)
                .extracting(
                        OrderResponseDto::userId,
                        OrderResponseDto::bookTitle,
                        OrderResponseDto::totalAmount
                )
                .usingComparatorForType(BigDecimal::compareTo, BigDecimal.class)   // ← это решает проблему
                .containsExactlyInAnyOrder(
                        tuple(u1.getId(), "Kotlin in Action 2", new BigDecimal("3.00")),
                        tuple(u2.getId(), "Kotlin illustrated", new BigDecimal("4.00"))
                );
    }

    @DisplayName("Получение заказа по id")
    @Test
    void getOderById_shouldReturnDto_whenOrderExists() {
        User u1 = userRepository.save(new User("alice", "alice@example.com"));
        BigDecimal amount = new BigDecimal("3.00").stripTrailingZeros();
        Order o1 = new Order(u1, "Kotlin in Action 2", amount);
        orderRepository.save(o1);
        OrderResponseDto dto = orderService.getOrderById(o1.getId());
        assertThat(dto.userId()).isEqualTo(u1.getId());
        assertThat(dto.bookTitle()).isEqualTo("Kotlin in Action 2");
        assertThat(dto.totalAmount()).isEqualByComparingTo(amount);
    }


    @DisplayName("Создание заказа")
    @Test
    void createOrder_shouldCreateOrderAndReturnDto() {
        // given - подготовка
        User user = userRepository.save(new User("alice", "alice@example.com"));

        OrderRequestDto createDto = new OrderRequestDto(
                user.getId(),                     // или userId в DTO
                "Effective Java 3rd Edition",
                new BigDecimal("49.99")
        );

        // when - действие
        OrderResponseDto createdDto = orderService.create(createDto);

        // then - проверки
        assertThat(createdDto.id()).isNotNull();
        assertThat(createdDto.id()).isGreaterThan(0L);

        assertThat(createdDto.userId()).isEqualTo(user.getId());
        assertThat(createdDto.bookTitle()).isEqualTo("Effective Java 3rd Edition");
        assertThat(createdDto.totalAmount())
                .isEqualByComparingTo(new BigDecimal("49.99"));

        // Проверяем, что в базе действительно сохранено
        Order savedOrder = orderRepository.findById(createdDto.id())
                .orElseThrow(() -> new AssertionError("Order should be saved"));

        assertThat(savedOrder.getUser().getId()).isEqualTo(user.getId());
        assertThat(savedOrder.getBookTitle()).isEqualTo("Effective Java 3rd Edition");
        assertThat(savedOrder.getTotalAmount())
                .isEqualByComparingTo(new BigDecimal("49.99"));
    }


    @DisplayName("1. Создание заказа — несуществующий пользователь")
    @Test
    void createOrder_shouldThrowWhenUserNotFound() {
        OrderRequestDto dto = new OrderRequestDto(
                999999L,                          // несуществующий userId
                "Some Book",
                new BigDecimal("29.99")
        );

        assertThatThrownBy(() -> orderService.create(dto))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("Пользователь с таким id не найден");

        // Важно: ничего не сохранилось в базу
        assertThat(orderRepository.count()).isZero();
    }


    /// => Создание заказа — нулевая или отрицательная сумма
    @Test
    void createOrder_shouldThrowWhenAmountIsZeroOrNegative() {
        User user = userRepository.save(new User("test", "test@mail.com"));
        List<BigDecimal> invalidAmounts = List.of(
                BigDecimal.ZERO,
                new BigDecimal("-0.01"),
                new BigDecimal("-100.00")
        );
        for (BigDecimal amount : invalidAmounts) {
            OrderRequestDto dto = new OrderRequestDto(
                    user.getId(),
                    "Invalid Book",
                    amount
            );

            assertThatThrownBy(() -> orderService.create(dto))
                    .isInstanceOf(IllegalArgumentException.class)   // или ValidationException / OrderAmountException
                    .hasMessageContaining("Amount must be positive");

            // база осталась чистой
            assertThat(orderRepository.count()).isZero();
        }
    }


    /// => Создание заказа — пустое/null название книги
    @Test
    void createOrder_shouldThrowWhenBookTitleIsBlank() {
        User user = userRepository.save(new User("alice", "a@mail.com"));
        List<String> invalidTitles = List.of("", " ", "   ", "\t", "\n   ");
        for (String title : invalidTitles) {
            OrderRequestDto dto = new OrderRequestDto(
                    user.getId(),
                    title,
                    new BigDecimal("19.99")
            );
            assertThatThrownBy(() -> orderService.create(dto))
                    .isInstanceOfAny(IllegalArgumentException.class, ConstraintViolationException.class)
                    .hasMessageContaining("Book title must not be blank");

            assertThat(orderRepository.count()).isZero();
        }
    }


    /// => Получение заказа — несуществующий id

    @Test
    void getOrderById_shouldThrowWhenOrderNotFound() {
        Long nonExistentId = 777777L;

        assertThatThrownBy(() -> orderService.getOrderById(nonExistentId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining("Order not found");
//                .hasMessageContaining("777777")
//                .hasMessageContaining("not found");

        // Никаких сайд-эффектов
        assertThat(orderRepository.count()).isZero();
    }


    /// => Получение заказа —id =null/отрицательный /0
    @Test
    void getOrderById_shouldThrowWhenIdIsNull() {
        assertThatThrownBy(() -> orderService.getOrderById(null))
                .isInstanceOfAny(NullPointerException.class, IllegalArgumentException.class);
    }

    @Test
    void getOrderById_shouldThrowOnNonPositiveId() {
        List<Long> nonPositiveIds = List.of(0L, -1L, -42L, Long.MIN_VALUE);

        for (Long id : nonPositiveIds) {
            assertThatThrownBy(() -> orderService.getOrderById(id))
                    .isInstanceOfAny(IllegalArgumentException.class, ValidationException.class)
                    .hasMessageContaining("id")
                    .hasMessageContaining("positive");
        }
    }

    @DisplayName("Создание заказа — слишком большая сумма (если есть ограничение)")
    @Test
    void createOrder_shouldThrowWhenAmountTooLarge() {
        User user = userRepository.save(new User("bob", "b@mail.com"));
        BigDecimal tooLarge = new BigDecimal("1000000.00");

        OrderRequestDto dto = new OrderRequestDto(user.getId(), "Expensive Book", tooLarge);

        assertThatThrownBy(() -> orderService.create(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Amount exceeds maximum allowed value of 99999.99");  // ← точное совпадение

        assertThat(orderRepository.count()).isZero();
    }


    /// => Удаление заказа


    // ───────────────────────────────────────────────
    // 1. Успешное удаление существующего заказа
    // ───────────────────────────────────────────────
    @Test
    void deleteOrder_shouldRemoveOrder_whenOrderExists() {
        // given
        User user = userRepository.save(new User("alice", "alice@example.com"));

        Order order = new Order(user, "Clean Code", new BigDecimal("35.00"));
        Order saved = orderRepository.save(order);
        Long orderId = saved.getId();

        assertTrue(orderRepository.existsById(orderId));

        // when
        orderService.deleteOrder(orderId);

        // then
        assertFalse(orderRepository.existsById(orderId));
        assertThat(orderRepository.findAll()).isEmpty();   // если это был единственный заказ
    }

    // ───────────────────────────────────────────────
    // 2. Попытка удалить несуществующий заказ → исключение
    // ───────────────────────────────────────────────
    @Test
    void deleteOrder_shouldThrowNotFound_whenOrderDoesNotExist() {
        Long nonExistentId = 777L;

        assertThatThrownBy(() -> orderService.deleteOrder(nonExistentId))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessage("Order with id 777 not found")
                .hasMessageContaining("777");

        // база не изменилась
        assertThat(orderRepository.count()).isZero();
    }

    // ───────────────────────────────────────────────
    // 3. Удаление уменьшает количество записей
    // ───────────────────────────────────────────────
    @Test
    void deleteOrder_shouldDecreaseCount() {
        User user = userRepository.save(new User("bob", "bob@example.com"));

        orderRepository.saveAll(List.of(
                new Order(user, "Book A", new BigDecimal("10.00")),
                new Order(user, "Book B", new BigDecimal("20.00")),
                new Order(user, "Book C", new BigDecimal("30.00"))
        ));

        long initialCount = orderRepository.count();
        Long idToDelete = orderRepository.findAll().get(1).getId(); // второй заказ

        orderService.deleteOrder(idToDelete);

        assertThat(orderRepository.count()).isEqualTo(initialCount - 1);
        assertFalse(orderRepository.existsById(idToDelete));
    }

    // ───────────────────────────────────────────────
    // 4. Повторное удаление того же заказа → тоже исключение
    // ───────────────────────────────────────────────
    @Test
    void deleteOrder_calledTwice_shouldThrowOnSecondCall() {
        User user = userRepository.save(new User("charlie", "c@example.com"));
        Order saved = orderRepository.save(new Order(user, "Test Book", new BigDecimal("15.00")));
        Long id = saved.getId();

        // первое удаление — успешно
        orderService.deleteOrder(id);
        assertFalse(orderRepository.existsById(id));

        // второе удаление — уже не найден
        assertThatThrownBy(() -> orderService.deleteOrder(id))
                .isInstanceOf(OrderNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    // ───────────────────────────────────────────────
    // 5. Некорректный id (null, отрицательный, 0) — если сервис проверяет
    // ───────────────────────────────────────────────
    @Test
    void deleteOrder_shouldThrowOnInvalidId() {
        List<Long> invalidIds = Arrays.asList(null, 0L, -1L, -999L);

        for (Long invalidId : invalidIds) {
            assertThatThrownBy(() -> orderService.deleteOrder(invalidId))
                    .isInstanceOfAny(IllegalArgumentException.class, ValidationException.class)
                    .hasMessageContaining("id")
                    .hasMessageContaining("positive");
        }
    }
}