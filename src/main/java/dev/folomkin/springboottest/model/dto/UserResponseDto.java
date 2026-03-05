package dev.folomkin.springboottest.model.dto;

import dev.folomkin.springboottest.model.entity.User;

import java.time.LocalDateTime;

/**
 * DTO for {@link User}
 */
public record UserResponseDto(
        Long id,
        String username,
        String email,
        LocalDateTime createdAt
) {
}