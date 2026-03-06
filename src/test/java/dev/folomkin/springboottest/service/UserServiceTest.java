package dev.folomkin.springboottest.service;

import dev.folomkin.springboottest.exception.OrderNotFoundException;
import dev.folomkin.springboottest.exception.UserAlreadyExistsException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.mapper.UserMapper;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;


    ///-> Test by create User

    @Test
    public void createUser_shouldSaveUserAndReturnDto_whenDataIsValid() {

        // given
        UserRequestDto createDto = new UserRequestDto(
                "Alice",
                "alice@email.ru"
        );

        User savedEntity = new User(
                42L,
                "Alice",
                "alice@email.ru",
                LocalDateTime.now()
        );

//        when(userRepository.existsByEmail(createDto.email())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(savedEntity);

        // when
        UserResponseDto result = userService.createUser(createDto);

        // then
        assertNotNull(result);
        assertEquals(42L, result.id());
        assertEquals("Alice", result.username());
        assertEquals("alice@email.ru", result.email());
        verify(userRepository).save(any(User.class));
    }


    @Test
    void createUser_shouldThrowException_whenEmailAlreadyExists() {

        UserRequestDto dto = new UserRequestDto(
                "duplicate",
                "exists@example.com"
        );
        when(userRepository.existsByEmail(dto.email())).thenReturn(true);
        assertThrows(UserAlreadyExistsException.class,
                () -> userService.createUser(dto));
        verify(userRepository).existsByEmail(dto.email());
        verify(userRepository, never()).save(any());
    }


    ///-> Test by find User by id
    @Test
    void getUserById_shouldReturnUser() {
        // given
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setUsername("john");
        user.setEmail("john@test.com");
        user.setCreatedAt(LocalDateTime.now());

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // when
        UserResponseDto result = userService.getUserById(userId);

        // then
        assertNotNull(result);
        assertEquals(userId, result.id());
        assertEquals("john", result.username());
        assertEquals("john@test.com", result.email());

        verify(userRepository).findById(userId);
    }


    @Test
    void getUserById_shouldThrowException_whenUserNotFound() {
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class,
                () -> userService.getUserById(userId));
        verify(userRepository).findById(userId);
    }


    /// -> Test by find all Users
    @Test
    void getAllUsers_shouldReturnListOfUsers() {

        User user1 = new User();
        user1.setId(1L);
        user1.setUsername("john");
        user1.setEmail("john@test.com");

        User user2 = new User();
        user2.setId(2L);
        user2.setUsername("anna");
        user2.setEmail("anna@test.com");

        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponseDto> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertEquals("john", result.get(0).username());
        assertEquals("anna", result.get(1).username());

        verify(userRepository).findAll();
    }

    @Test
    void deleteUser_shouldDeleteUser_whenUserExists() {
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(true);
        userService.deleteUser(userId);
        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }


    @DisplayName("Тест удаления пользователя, пользователь не найден")
    @Test
    public void deleteOrder_shouldDeleteOrder_whenOrderNotFound() {
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(false);
        assertThrows(
                UserNotFoundException.class,
                () -> userService.deleteUser(userId)
        );
        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(userId);
    }
}
