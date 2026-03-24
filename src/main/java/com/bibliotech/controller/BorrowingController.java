package com.bibliotech.controller;

import com.bibliotech.dto.BorrowingRequestDto;
import com.bibliotech.dto.BorrowingResponseDto;
import com.bibliotech.service.BorrowingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/borrowings")
@RequiredArgsConstructor
public class BorrowingController {

    private final BorrowingService borrowingService;

    @PostMapping("/checkout")
    public ResponseEntity<BorrowingResponseDto> checkout(@Valid @RequestBody BorrowingRequestDto request) {
        BorrowingResponseDto borrowing = borrowingService.processBorrowing(
                request.getBookId(), request.getUserId()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(borrowing);
    }

    @PostMapping("/return/{id}")
    public ResponseEntity<BorrowingResponseDto> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(borrowingService.processReturn(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BorrowingResponseDto>> getUserBorrowings(@PathVariable Long userId) {
        return ResponseEntity.ok(borrowingService.getActiveBorrowingsByUser(userId));
    }
}
