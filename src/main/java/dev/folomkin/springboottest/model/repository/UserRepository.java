package dev.folomkin.springboottest.model.repository;

import dev.folomkin.springboottest.model.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
}
