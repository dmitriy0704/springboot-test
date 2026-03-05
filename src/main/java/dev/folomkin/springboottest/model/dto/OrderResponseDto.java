package dev.folomkin.springboottest.model.dto;

import dev.folomkin.springboottest.model.entity.Order;
import dev.folomkin.springboottest.model.entity.User;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO for {@link Order}
 */
public record OrderResponseDto(Long id,
                               Long userId,
                               String bookTitle,
                               LocalDateTime orderDate,
                               BigDecimal totalAmount) {
}