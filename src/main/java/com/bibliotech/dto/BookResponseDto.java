package com.bibliotech.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BookResponseDto {

    private Long id;
    private String isbn;
    private String title;
    private Integer stockDisponible;
    private List<AuthorResponseDto> authors;
    private Set<String> categories;
    private LocalDateTime createdDate;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class AuthorResponseDto {
        private Long id;
        private String name;
        private String biography;
    }
}
