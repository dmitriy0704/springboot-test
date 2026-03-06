package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.exception.UserAlreadyExistsException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.mapper.UserMapper;
import dev.folomkin.springboottest.model.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponseDto createUser(UserRequestDto dto) {

        if (userRepository.existsByEmail(dto.email())) {
            throw new UserAlreadyExistsException("Пользователь уже существует");
        }

        User user = UserMapper.toEntity(dto);
        User saved = userRepository.save(user);
        return UserMapper.toUserResponseDto(saved);
    }

    public List<UserResponseDto> getAllUsers() {
        return UserMapper.toUserResponseDtos(userRepository.findAll());
    }

    public UserResponseDto getUserById(Long id) {
        return UserMapper.toUserResponseDto(
                userRepository.findById(id).orElseThrow(
                        () -> new UserNotFoundException(
                                "User with id " + id + " not found"
                        )
                ));
    }


    public void deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found");
        }

        userRepository.deleteById(id);
    }
}
