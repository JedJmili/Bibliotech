package com.bibliotech.service;

import com.bibliotech.dto.BorrowingResponseDto;
import com.bibliotech.exception.BorrowingLimitExceededException;
import com.bibliotech.exception.OutOfStockException;
import com.bibliotech.mapper.BorrowingMapper;
import com.bibliotech.model.entity.Book;
import com.bibliotech.model.entity.Borrowing;
import com.bibliotech.model.entity.User;
import com.bibliotech.model.enums.BorrowingStatus;
import com.bibliotech.model.enums.Role;
import com.bibliotech.repository.BookRepository;
import com.bibliotech.repository.BorrowingRepository;
import com.bibliotech.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires - BorrowingService")
class BorrowingServiceTest {

        @Mock
        private BookRepository bookRepository;

        @Mock
        private BorrowingRepository borrowingRepository;

        @Mock
        private UserRepository userRepository;

        @Mock
        private BorrowingMapper borrowingMapper;

        @InjectMocks
        private BorrowingService borrowingService;

        private Book book;
        private User user;

        @BeforeEach
        void setUp() {
                book = Book.builder()
                                .id(1L)
                                .isbn("978-2-1234-5678-0")
                                .title("Clean Code")
                                .stockDisponible(5)
                                .build();

                user = User.builder()
                                .id(1L)
                                .username("jean.dupont")
                                .password("encoded_password")
                                .email("jean@example.com")
                                .role(Role.USER)
                                .build();
        }

    @Test
    @DisplayName("Cas 1 : Succès de l'emprunt - stock suffisant et limite non atteinte")
    void processBorrowing_Success() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(borrowingRepository.countByUserIdAndStatus(1L, BorrowingStatus.ONGOING)).thenReturn(0L);
        when(bookRepository.save(any(Book.class))).thenReturn(book);

        Borrowing savedBorrowing = Borrowing.builder()
                .id(1L)
                .book(book)
                .user(user)
                .borrowDate(LocalDateTime.now())
                .status(BorrowingStatus.ONGOING)
                .build();
        when(borrowingRepository.save(any(Borrowing.class))).thenReturn(savedBorrowing);

        BorrowingResponseDto expectedDto = BorrowingResponseDto.builder()
                .id(1L)
                .bookTitle("Clean Code")
                .bookIsbn("978-2-1234-5678-0")
                .userName("jean.dupont")
                .status(BorrowingStatus.ONGOING)
                .build();
        when(borrowingMapper.toResponseDto(any(Borrowing.class))).thenReturn(expectedDto);

        // When
        BorrowingResponseDto result = borrowingService.processBorrowing(1L, 1L);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getBookTitle()).isEqualTo("Clean Code");
        assertThat(result.getStatus()).isEqualTo(BorrowingStatus.ONGOING);

        verify(bookRepository).findById(1L);
        verify(bookRepository).save(any(Book.class));
        verify(borrowingRepository).save(any(Borrowing.class));
        assertThat(book.getStockDisponible()).isEqualTo(4); // Stock décrémenté
    }

        @Test
        @DisplayName("Cas 2 : Échec - stock épuisé (stock = 0)")
        void processBorrowing_OutOfStock_ThrowsException() {
                // Given
                book.setStockDisponible(0);
                when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

                // When / Then
                assertThatThrownBy(() -> borrowingService.processBorrowing(1L, 1L))
                                .isInstanceOf(OutOfStockException.class)
                                .hasMessageContaining("978-2-1234-5678-0");

                verify(borrowingRepository, never()).save(any(Borrowing.class));
        }

    @Test
    @DisplayName("Cas 3 : Échec - limite de 3 emprunts atteinte")
    void processBorrowing_LimitExceeded_ThrowsException() {
        // Given
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(borrowingRepository.countByUserIdAndStatus(1L, BorrowingStatus.ONGOING)).thenReturn(3L);

        // When / Then
        assertThatThrownBy(() -> borrowingService.processBorrowing(1L, 1L))
                .isInstanceOf(BorrowingLimitExceededException.class)
                .hasMessageContaining("3 emprunts");

        verify(borrowingRepository, never()).save(any(Borrowing.class));
    }
}
