package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.mapper.UserMapper;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDto createUser(UserRequestDto dto) {
        User user = UserMapper.toEntity(dto);
        User saved = userRepository.save(user);
        return UserMapper.toUserResponseDto(saved);
    }
}
