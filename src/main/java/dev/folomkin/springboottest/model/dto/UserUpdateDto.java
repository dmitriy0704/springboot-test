package dev.folomkin.springboottest.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record UserUpdateDto(
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String username,

        @JsonInclude(JsonInclude.Include.NON_NULL)
        String email
) {}