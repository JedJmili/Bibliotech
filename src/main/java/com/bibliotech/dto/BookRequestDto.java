package com.bibliotech.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.util.List;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BookRequestDto {

    @NotBlank(message = "L'ISBN est obligatoire")
    private String isbn;

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    @Min(value = 0, message = "Le stock ne peut pas être négatif")
    private Integer stockDisponible;

    private List<AuthorDto> authors;

    private Set<String> categoryLabels;

    @Getter @Setter
    @NoArgsConstructor @AllArgsConstructor
    @Builder
    public static class AuthorDto {
        private String name;
        private String biography;
    }
}
