package dev.folomkin.springboottest.model.mapper;

import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;

import java.util.List;

public class UserMapper {
    public static User toEntity(UserRequestDto dto) {
        return new User(dto.username(), dto.email());
    }

    public static UserResponseDto toUserResponseDto(User user) {
        return new UserResponseDto(
                user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt()
        );
    }

    public static List<UserResponseDto> toUserResponseDtos(List<User> users) {
        return users.stream().map(
                UserMapper::toUserResponseDto
        ).toList();
    }
}