package com.bibliotech.service;

import com.bibliotech.dto.BookRequestDto;
import com.bibliotech.dto.BookResponseDto;
import com.bibliotech.exception.BookNotFoundException;
import com.bibliotech.exception.DuplicateIsbnException;
import com.bibliotech.mapper.BookMapper;
import com.bibliotech.model.entity.Author;
import com.bibliotech.model.entity.Book;
import com.bibliotech.model.entity.Category;
import com.bibliotech.repository.BookRepository;
import com.bibliotech.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;
    private final BookMapper bookMapper;

    @Transactional(readOnly = true)
    public Page<BookResponseDto> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable)
                .map(bookMapper::toResponseDto);
    }

    @Transactional(readOnly = true)
    public BookResponseDto getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
        return bookMapper.toResponseDto(book);
    }

    @Transactional(readOnly = true)
    public BookResponseDto getBookByIsbn(String isbn) {
        Book book = bookRepository.findByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException(isbn));
        return bookMapper.toResponseDto(book);
    }

    @Transactional
    public BookResponseDto createBook(BookRequestDto request) {
        // Vérifier l'unicité de l'ISBN
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateIsbnException(request.getIsbn());
        }

        Book book = Book.builder()
                .isbn(request.getIsbn())
                .title(request.getTitle())
                .stockDisponible(request.getStockDisponible())
                .build();

        // Ajouter les auteurs
        if (request.getAuthors() != null) {
            List<Author> authors = request.getAuthors().stream()
                    .map(a -> Author.builder()
                            .name(a.getName())
                            .biography(a.getBiography())
                            .book(book)
                            .build())
                    .toList();
            book.setAuthors(authors);
        }

        // Associer ou créer les catégories
        if (request.getCategoryLabels() != null) {
            Set<Category> categories = new HashSet<>();
            for (String label : request.getCategoryLabels()) {
                Category category = categoryRepository.findByLabel(label)
                        .orElseGet(() -> categoryRepository.save(
                                Category.builder().label(label).build()
                        ));
                categories.add(category);
            }
            book.setCategories(categories);
        }

        Book saved = bookRepository.save(book);
        return bookMapper.toResponseDto(saved);
    }

    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        bookRepository.deleteById(id);
    }
}
