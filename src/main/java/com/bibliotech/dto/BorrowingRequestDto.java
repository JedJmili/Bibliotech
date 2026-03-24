package com.bibliotech.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BorrowingRequestDto {

    @NotNull(message = "L'ID du livre est obligatoire")
    private Long bookId;

    @NotNull(message = "L'ID de l'utilisateur est obligatoire")
    private Long userId;
}
