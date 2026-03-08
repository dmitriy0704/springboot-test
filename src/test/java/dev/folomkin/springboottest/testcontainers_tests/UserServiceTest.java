package dev.folomkin.springboottest.testcontainers_tests;


import dev.folomkin.springboottest.exception.DuplicateEmailException;
import dev.folomkin.springboottest.exception.UserAlreadyExistsException;
import dev.folomkin.springboottest.exception.UserNotFoundException;
import dev.folomkin.springboottest.model.dto.UserRequestDto;
import dev.folomkin.springboottest.model.dto.UserResponseDto;
import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.mapper.UserMapper;
import dev.folomkin.springboottest.model.repository.UserRepository;
import dev.folomkin.springboottest.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.tuple;
import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@SpringBootTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserServiceTest {


    @Container
    @ServiceConnection  // Spring Boot 3.1+ магия
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    // ───────────────────────────────────────────────
    // 1. getAllUsers — пустая база
    // ───────────────────────────────────────────────
    @Test
    void getAllUsers_shouldReturnEmptyList_whenNoUsers() {
        List<UserResponseDto> result = userService.getAllUsers();
        assertThat(result).isEmpty();
    }


    // ───────────────────────────────────────────────
    // 2. getAllUsers — несколько пользователей
    // ───────────────────────────────────────────────
    @Test
    void getAllUsers_shouldReturnMappedDtos() {
        // prepare
        User u1 = new User("alice", "alice@example.com");
        User u2 = new User("bob", "bob@example.com");
        userRepository.saveAll(List.of(u1, u2));

        // act
        List<UserResponseDto> dtos = userService.getAllUsers();

        // assert
        assertThat(dtos)
                .hasSize(2)
                .extracting(UserResponseDto::username, UserResponseDto::email)
                .containsExactlyInAnyOrder(
                        tuple("alice", "alice@example.com"),
                        tuple("bob", "bob@example.com")
                );
    }

    // ───────────────────────────────────────────────
    // 3. getUserById — успешный кейс
    // ───────────────────────────────────────────────
    @Test
    void getUserById_shouldReturnDto_whenUserExists() {
        // prepare
        User saved = userRepository.save(new User("charlie", "charlie@ya.ru"));
        Long id = saved.getId();

        // act
        UserResponseDto dto = userService.getUserById(id);

        // assert
        assertThat(dto.id()).isEqualTo(id);
        assertThat(dto.username()).isEqualTo("charlie");
        assertThat(dto.email()).isEqualTo("charlie@ya.ru");
        // если в DTO есть другие поля — проверяй их тоже
    }


    // ───────────────────────────────────────────────
    // 4. getUserById — пользователь не найден → исключение
    // ───────────────────────────────────────────────
    @Test
    void getUserById_shouldThrowNotFound_whenUserDoesNotExist() {
        Long nonExistentId = 999L;

        assertThatThrownBy(() -> userService.getUserById(nonExistentId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User with id 999 not found");
    }


    // ───────────────────────────────────────────────
    // 5. getAllUsers — проверка сортировки (если findAll без @OrderBy)
    //    (по умолчанию сортировка по id, но лучше явно проверить)
    // ───────────────────────────────────────────────
    @Test
    void getAllUsers_shouldBeSortedById() {
        User u3 = userRepository.save(new User("z-user", "z@last.com"));   // id будет наибольшим
        User u1 = userRepository.save(new User("a-user", "a@first.com"));  // id меньше
        List<UserResponseDto> dtos = userService.getAllUsers();
        assertThat(dtos)
                .extracting(UserResponseDto::id)
                .isSorted();  // AssertJ проверяет естественный порядок (по возрастанию id)
    }


    @Test
    void shouldCreateUser() {
        UserRequestDto dto = new UserRequestDto("Alice", "alice@example.com");
        User user = UserMapper.toEntity(dto);
        User created = userRepository.save(user);
        assertNotNull(created.getId());
        assertEquals("Alice", created.getUsername());
        // Проверяем, что в БД действительно сохранено
        Optional<User> found = userRepository.findById(created.getId());
        assertTrue(found.isPresent());
        // Проверяем, что email был отправлен
//        verify(emailService).sendWelcomeEmail("alice@example.com");
    }


    @Test
    void shouldThrowOnDuplicateEmail() {
        // Предварительно создаём пользователя
        userRepository.save(new User("Bob", "bob@example.com"));
        UserRequestDto duplicate = new UserRequestDto("Bob2", "bob@example.com");
        assertThrows(UserAlreadyExistsException.class,
                () -> userService.createUser(duplicate));
    }


    @Test
    void shouldUpdateUsername() {
        User saved = userRepository.save(new User("OldName", "test@mail.com"));
        User updated = userService.updateUsername(saved.getId(), "NewName");
        assertEquals("NewName", updated.getUsername());
        // Проверяем в БД
        User fromDb = userRepository.findById(saved.getId()).orElseThrow();
        assertEquals("NewName", fromDb.getUsername());
    }


    @Test
    void deleteUser_shouldDeleteExistingUser() {
        User saved = userRepository.save(new User("ToDelete", "delete@me.now"));
        Long id = saved.getId();
        userService.deleteUser(id);
        assertFalse(userRepository.existsById(id));
    }

    @Test
    void deleteUser_shouldThrowWhenNotFound() {
        assertThatThrownBy(() -> userService.deleteUser(777L))
                .isInstanceOf(UserNotFoundException.class);
    }

    // ───────────────────────────────────────────────
    // Успешное удаление существующего пользователя
    // ───────────────────────────────────────────────
    @Test
    void deleteUser_shouldRemoveUser_whenUserExists() {
        // given
        User user = new User("Alice", "alice@example.com");
        User saved = userRepository.save(user);
        Long id = saved.getId();
        assertTrue(userRepository.existsById(id));           // проверяем, что он реально есть
        // when
        userService.deleteUser(id);
        // then
        assertFalse(userRepository.existsById(id));          // больше нет в базе
        assertThat(userRepository.findAll()).hasSize(0);     // если это был единственный
    }


    // ───────────────────────────────────────────────
    // Попытка удалить несуществующего пользователя → исключение
    // ───────────────────────────────────────────────
    @Test
    void deleteUser_shouldThrowNotFound_whenUserDoesNotExist() {
        // given
        Long nonExistentId = 999999L;
        assertFalse(userRepository.existsById(nonExistentId));

        // when + then
        assertThatThrownBy(() -> userService.deleteUser(nonExistentId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User with id " + nonExistentId + " not found")
                .hasMessageContaining("999999");   // опционально — проверка id в сообщении
    }

    // ───────────────────────────────────────────────
    // Вариант: проверка через count()
    // ───────────────────────────────────────────────
    @Test
    void deleteUser_shouldDecreaseCount() {
        // given
        userRepository.save(new User("Bob", "bob@example.com"));
        userRepository.save(new User("Charlie", "charlie@example.com"));
        long initialCount = userRepository.count();
        Long idToDelete = userRepository.findAll().get(0).getId();
        // when
        userService.deleteUser(idToDelete);
        // then
        assertThat(userRepository.count()).isEqualTo(initialCount - 1);
    }

    // ───────────────────────────────────────────────
    // Вариант: idempotent delete (если метод будет вызван повторно)
    // ───────────────────────────────────────────────
    @Test
    void deleteUser_calledTwice_shouldThrowOnSecondCall() {
        // given
        User saved = userRepository.save(new User("Dave", "dave@example.com"));
        Long id = saved.getId();
        // first call — успешно
        userService.deleteUser(id);
        assertFalse(userRepository.existsById(id));
        // second call — уже не найден
        assertThatThrownBy(() -> userService.deleteUser(id))
                .isInstanceOf(UserNotFoundException.class);
    }
}
