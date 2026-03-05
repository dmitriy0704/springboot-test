package dev.folomkin.springboottest.model.dto;

import dev.folomkin.springboottest.model.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * DTO for {@link User}
 */
public record UserRequestDto(
        @NotBlank String username,
        @NotBlank @Email String email
) {
}