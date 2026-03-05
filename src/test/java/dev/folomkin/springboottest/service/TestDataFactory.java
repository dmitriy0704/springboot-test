package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.model.dto.OrderRequestDto;
import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;

import java.math.BigDecimal;

public class TestDataFactory {

    public static User user() {
        User user = new User();
        user.setId(1L);
        user.setUsername("john");
        user.setEmail("john@test.com");
        return user;
    }

    public static Order order(User user) {
        Order order = new Order(
                user,
                "Spring Boot",
                BigDecimal.valueOf(30)
        );
        order.setId(10L);
        return order;
    }

    public static OrderRequestDto orderRequestDto() {
        return new OrderRequestDto(
                1L,
                "Spring Boot",
                BigDecimal.valueOf(30)
        );
    }
}