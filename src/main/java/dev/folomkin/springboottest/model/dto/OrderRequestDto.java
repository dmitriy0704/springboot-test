package dev.folomkin.springboottest.model.dto;

import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;

import java.math.BigDecimal;

/**
 * DTO for {@link Order}
 */
public record OrderRequestDto(User user, String bookTitle,
                              BigDecimal totalAmount) {
}