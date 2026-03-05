package dev.folomkin.springboottest.model.mapper;

import dev.folomkin.springboottest.model.dto.BookDto;
import dev.folomkin.springboottest.model.entity.Book;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface BookMapper {
    Book toEntity(BookDto bookDto1);

    BookDto toBookDto1(Book book);
}