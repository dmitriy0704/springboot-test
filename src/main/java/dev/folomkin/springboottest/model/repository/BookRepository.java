package dev.folomkin.springboottest.model.repository;

import dev.folomkin.springboottest.model.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookRepository extends JpaRepository<Book, Long> {
}
