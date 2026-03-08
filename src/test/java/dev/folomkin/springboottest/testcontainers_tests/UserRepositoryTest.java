package dev.folomkin.springboottest.testcontainers_tests;


import dev.folomkin.springboottest.model.entity.User;
import dev.folomkin.springboottest.model.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Testcontainers
public class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16")
                    .withDatabaseName("testdb")
                    .withUsername("test")
                    .withPassword("test");


    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;


    // ───────────────────────────────────────────────
    // 1. Сохранение + поиск по id
    // ───────────────────────────────────────────────
    @Test
    void shouldSavePerson() {
        User user = new User("Alice","alice@mail.ru");
        User saved = userRepository.save(user);
        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);

        Optional<User> found = userRepository.findById(user.getId());
        assertTrue(found.isPresent());
        assertEquals("Alice", found.get().getUsername());
        assertEquals("alice@mail.ru", found.get().getEmail());

    }


    // ───────────────────────────────────────────────
    // 2. Поиск всех пользователей
    // ───────────────────────────────────────────────
    @Test
    void shouldFindAllUsers() {
        userRepository.save(new User("Alice", "alice@mail.ru"));
        userRepository.save(new User("Bob",   "bob@example.com"));
        userRepository.save(new User("Charlie", "charlie@ya.ru"));

        List<User> all = userRepository.findAll();

        assertThat(all)
                .hasSize(3)
                .extracting(User::getUsername)
                .containsExactlyInAnyOrder("Alice", "Bob", "Charlie");
    }


    // ───────────────────────────────────────────────
    // 3. Удаление по id
    // ───────────────────────────────────────────────
    @Test
    void shouldDeleteUserById() {
        User user = userRepository.save(new User("ToDelete", "delete@me.com"));

        userRepository.deleteById(user.getId());

        Optional<User> afterDelete = userRepository.findById(user.getId());
        assertFalse(afterDelete.isPresent());
    }

    // ───────────────────────────────────────────────
    // 4. Удаление сущности (не по id)
    // ───────────────────────────────────────────────
    @Test
    void shouldDeleteEntity() {
        User user = userRepository.save(new User("Eve", "eve@evil.com"));
        userRepository.delete(user);
        assertFalse(userRepository.existsById(user.getId()));
    }


    // ───────────────────────────────────────────────
    // 5. existsById / existsByEmail (если есть такой метод)
    // ───────────────────────────────────────────────
    @Test
    void shouldCheckExistsByEmail() {
        userRepository.save(new User("Frank", "frank@mail.com"));
        assertTrue(userRepository.existsByEmail("frank@mail.com"));
        assertFalse(userRepository.existsByEmail("nonexistent@mail.com"));
    }

    // ───────────────────────────────────────────────
    // 6. Поиск по email (если добавишь метод в репозиторий)
    // ───────────────────────────────────────────────
    // UserRepository: Optional<User> findByEmail(String email);

    @Test
    void shouldFindByEmail() {
        userRepository.save(new User("Grace", "grace@hopper.com"));
        Optional<User> found = userRepository.findByEmail("grace@hopper.com");
        assertTrue(found.isPresent());
        assertEquals("Grace", found.get().getUsername());
    }

    // ───────────────────────────────────────────────
    // 7. Тест на уникальность email (если есть @Column(unique = true))
    // ───────────────────────────────────────────────
    @Test
    void shouldNotAllowDuplicateEmail() {
        userRepository.save(new User("Duplicate", "same@mail.com"));
        User duplicate = new User("Another", "same@mail.com");
        assertThrows(Exception.class, () -> userRepository.save(duplicate));
        // или более точно: DataIntegrityViolationException
    }

    // ───────────────────────────────────────────────
    // 8. Пустая база — findAll возвращает пустой список
    // ───────────────────────────────────────────────
    @Test
    void shouldReturnEmptyListWhenNoUsers() {
        List<User> all = userRepository.findAll();
        assertThat(all).isEmpty();
    }

    // ───────────────────────────────────────────────
    // 9. count()
    // ───────────────────────────────────────────────
    @Test
    void shouldReturnCorrectCount() {
        assertEquals(0, userRepository.count());

        userRepository.save(new User("One", "one@mail.com"));
        userRepository.save(new User("Two", "two@mail.com"));

        assertEquals(2, userRepository.count());
    }
}
