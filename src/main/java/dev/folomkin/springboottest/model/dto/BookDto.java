package dev.folomkin.springboottest.model.dto;

import lombok.Value;

import java.math.BigDecimal;

/**
 * DTO for {@link dev.folomkin.springboottest.model.entity.Book}
 */
@Value
public class BookDto {
    Long id;
    String title;
    String author;
    BigDecimal price;
}