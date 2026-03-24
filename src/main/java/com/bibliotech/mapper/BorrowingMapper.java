package com.bibliotech.mapper;

import com.bibliotech.dto.BorrowingResponseDto;
import com.bibliotech.model.entity.Borrowing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BorrowingMapper {

    @Mapping(target = "bookTitle", source = "book.title")
    @Mapping(target = "bookIsbn", source = "book.isbn")
    @Mapping(target = "userName", source = "user.username")
    BorrowingResponseDto toResponseDto(Borrowing borrowing);

    List<BorrowingResponseDto> toResponseDtoList(List<Borrowing> borrowings);
}
