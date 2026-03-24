package com.bibliotech.mapper;

import com.bibliotech.dto.BookResponseDto;
import com.bibliotech.model.entity.Author;
import com.bibliotech.model.entity.Book;
import com.bibliotech.model.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface BookMapper {

    @Mapping(target = "categories", source = "categories", qualifiedByName = "categoriesToLabels")
    @Mapping(target = "authors", source = "authors")
    BookResponseDto toResponseDto(Book book);

    BookResponseDto.AuthorResponseDto authorToDto(Author author);

    List<BookResponseDto> toResponseDtoList(List<Book> books);

    @Named("categoriesToLabels")
    default Set<String> categoriesToLabels(Set<Category> categories) {
        if (categories == null) return null;
        return categories.stream()
                .map(Category::getLabel)
                .collect(Collectors.toSet());
    }
}
