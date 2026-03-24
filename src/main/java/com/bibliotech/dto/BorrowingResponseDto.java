package com.bibliotech.dto;

import com.bibliotech.model.enums.BorrowingStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class BorrowingResponseDto {

    private Long id;
    private String bookTitle;
    private String bookIsbn;
    private String userName;
    private LocalDateTime borrowDate;
    private LocalDateTime returnDate;
    private BorrowingStatus status;
}
