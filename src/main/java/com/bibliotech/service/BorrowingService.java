package com.bibliotech.service;

import com.bibliotech.dto.BorrowingResponseDto;
import com.bibliotech.exception.BookNotFoundException;
import com.bibliotech.exception.BorrowingLimitExceededException;
import com.bibliotech.exception.OutOfStockException;
import com.bibliotech.mapper.BorrowingMapper;
import com.bibliotech.model.entity.Book;
import com.bibliotech.model.entity.Borrowing;
import com.bibliotech.model.entity.User;
import com.bibliotech.model.enums.BorrowingStatus;
import com.bibliotech.repository.BookRepository;
import com.bibliotech.repository.BorrowingRepository;
import com.bibliotech.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BorrowingService {

    private static final int MAX_ACTIVE_BORROWINGS = 3;

    private final BorrowingRepository borrowingRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;
    private final BorrowingMapper borrowingMapper;

    @Transactional
    public BorrowingResponseDto processBorrowing(Long bookId, Long userId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (book.getStockDisponible() <= 0) {
            throw new OutOfStockException(book.getIsbn());
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur non trouvé avec l'ID : " + userId));

        long activeCount = borrowingRepository.countByUserIdAndStatus(userId, BorrowingStatus.ONGOING);
        if (activeCount >= MAX_ACTIVE_BORROWINGS) {
            throw new BorrowingLimitExceededException(userId);
        }
        book.setStockDisponible(book.getStockDisponible() - 1);
        bookRepository.save(book);
        Borrowing borrowing = Borrowing.builder()
                .book(book)
                .user(user)
                .borrowDate(LocalDateTime.now())
                .status(BorrowingStatus.ONGOING)
                .build();

        Borrowing saved = borrowingRepository.save(borrowing);
        log.info("Emprunt créé - ID: {}, Livre: {}, Utilisateur: {}", saved.getId(), book.getTitle(), user.getUsername());

        return borrowingMapper.toResponseDto(saved);
    }

    /**
     * Marque un emprunt comme rendu et réincrémente le stock du livre.
     */
    @Transactional
    public BorrowingResponseDto processReturn(Long borrowingId) {
        Borrowing borrowing = borrowingRepository.findById(borrowingId)
                .orElseThrow(() -> new EntityNotFoundException("Emprunt non trouvé avec l'ID : " + borrowingId));

        if (borrowing.getStatus() == BorrowingStatus.RETURNED) {
            throw new IllegalStateException("Cet emprunt a déjà été retourné");
        }

        // Marquer comme rendu
        borrowing.setStatus(BorrowingStatus.RETURNED);
        borrowing.setReturnDate(LocalDateTime.now());
        borrowingRepository.save(borrowing);

        // Réincrémenter le stock
        Book book = borrowing.getBook();
        book.setStockDisponible(book.getStockDisponible() + 1);
        bookRepository.save(book);

        log.info("Livre retourné - Emprunt ID: {}, Livre: {}", borrowingId, book.getTitle());

        return borrowingMapper.toResponseDto(borrowing);
    }

    /**
     * Liste des emprunts actifs d'un utilisateur.
     */
    @Transactional(readOnly = true)
    public List<BorrowingResponseDto> getActiveBorrowingsByUser(Long userId) {
        List<Borrowing> borrowings = borrowingRepository.findByUserIdAndStatus(userId, BorrowingStatus.ONGOING);
        return borrowingMapper.toResponseDtoList(borrowings);
    }
}
