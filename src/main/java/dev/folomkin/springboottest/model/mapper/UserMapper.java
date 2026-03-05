package dev.folomkin.springboottest.model.mapper;

import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.springframework.stereotype.Component;

public class UserMapper {
    public static User toEntity(UserRequestDto dto){
        return new User(dto.username(), dto.email());
    };

    public static UserResponseDto toUserResponseDto(User user){
        return new UserResponseDto(
                user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt()
        );
    };
}