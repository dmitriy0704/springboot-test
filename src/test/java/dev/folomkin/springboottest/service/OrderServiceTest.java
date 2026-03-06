package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.exception.OrderNotFoundException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.dto.OrderResponseDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.OrderRepository;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {


    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;


    @DisplayName("Тест создания заказа")
    @Test
    public void create_shouldCreateOrder() {

        // given
        User user = TestDataFactory.user();
        OrderRequestDto dto = TestDataFactory.orderRequestDto();
        Order order = TestDataFactory.order(user);

        when(userRepository.findById(dto.userId())).thenReturn(Optional.of(user));
        when(orderRepository.save(any(Order.class))).thenReturn(order);

        // when

        OrderResponseDto result = orderService.create(dto);

        // then
        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Spring Boot", result.bookTitle());
        assertEquals(BigDecimal.valueOf(30), result.totalAmount());
        assertEquals(dto.userId(), result.userId());

        verify(userRepository).findById(dto.userId());
        verify(orderRepository).save(any(Order.class));

    }


    @DisplayName("Тест создания заказа, когда пользователь не найден")
    @Test
    void create_shouldThrowException_whenUserNotFound() {

        // given
        Long userId = 1L;

        OrderRequestDto dto = new OrderRequestDto(
                userId,
                "Spring Boot",
                BigDecimal.valueOf(30)
        );

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        // when / then
        assertThrows(UserNotFoundException.class,
                () -> orderService.create(dto));

        verify(userRepository).findById(userId);
        verify(orderRepository, never()).save(any());
    }


    @Test
    void create_shouldSaveCorrectOrder() {

        Long userId = 1L;

        OrderRequestDto dto = new OrderRequestDto(
                userId,
                "Spring Boot",
                BigDecimal.valueOf(30)
        );

        User user = new User();
        user.setId(userId);

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        orderService.create(dto);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);

        verify(orderRepository).save(captor.capture());

        Order savedOrder = captor.getValue();

        assertEquals("Spring Boot", savedOrder.getBookTitle());
        assertEquals(BigDecimal.valueOf(30), savedOrder.getTotalAmount());
        assertEquals(userId, savedOrder.getUser().getId());
    }


    @DisplayName("Тест показа всех заказов")
    @Test
    void getAllOrders_shouldReturnListOfOrders() {
        // given
        User user = new User("John", "john@mail.ru");

        Order order1 = new Order(user, "Book1", BigDecimal.valueOf(10));
        Order order2 = new Order(user, "Book2", BigDecimal.valueOf(20));

        List<Order> orders = List.of(order1, order2);

        when(orderRepository.findAll()).thenReturn(orders);

        // when
        List<OrderResponseDto> result = orderService.getAllOrders();

        // then
        assertEquals(2, result.size());
        verify(orderRepository).findAll();
    }

    @DisplayName("Тест удачного поиска заказа по id")
    @Test
    void getOrderById_shouldReturnOrder() {
        // given
        Long orderId = 1L;
        User user = new User("John", "john@mail.ru");

        Order order = new Order(user, "Book1", BigDecimal.valueOf(10));

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // when
        OrderResponseDto result = orderService.getOrderById(orderId);

        // then
        assertNotNull(result);
        verify(orderRepository).findById(orderId);
    }

    @DisplayName("Тест корректного маппинга заказа в DTO при поиске по id")
    @Test
    void getOrderById_shouldReturnMappedDtoFields() {
        // given
        Long orderId = 77L;
        Long userId = 12L;
        User user = new User();
        user.setId(userId);

        Order order = new Order(user, "Clean Code", BigDecimal.valueOf(45));
        order.setId(orderId);

        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        // when
        OrderResponseDto result = orderService.getOrderById(orderId);

        // then
        assertNotNull(result);
        assertEquals(orderId, result.id());
        assertEquals("Clean Code", result.bookTitle());
        assertEquals(BigDecimal.valueOf(45), result.totalAmount());
        assertEquals(userId, result.userId());
        verify(orderRepository).findById(orderId);
    }

    @DisplayName("Тест поиска заказа по id, заказ не найден")
    @Test
    void getOrderById_shouldThrowException_whenOrderNotFound() {
        // given
        Long orderId = 1L;
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        // when & then
        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.getOrderById(orderId)
        );
        verify(orderRepository).findById(orderId);
    }

    @DisplayName("Тест удаления заказа, заказ найден")
    @Test
    public void deleteOrder_shouldDeleteOrder_whenOrderExists() {
        Long orderId = 1L;
        when(orderRepository.existsById(orderId)).thenReturn(true);
        orderService.deleteOrder(orderId);
        verify(orderRepository).existsById(orderId);
        verify(orderRepository).deleteById(orderId);
    }

    @DisplayName("Тест удаления заказа, заказ не найден")
    @Test
    public void deleteOrder_shouldDeleteOrder_whenOrderNotFound() {
        Long orderId = 1L;
        when(orderRepository.existsById(orderId)).thenReturn(false);
        assertThrows(
                OrderNotFoundException.class,
                () -> orderService.deleteOrder(orderId)
        );
        verify(orderRepository).existsById(orderId);
        verify(orderRepository, never()).deleteById(orderId);
    }


}
