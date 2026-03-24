package com.bibliotech.controller;

import com.bibliotech.model.document.BookDocument;
import com.bibliotech.repository.BookDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/reactive/books")
@RequiredArgsConstructor
public class BookReactiveController {

    private final BookDocumentRepository bookDocumentRepository;

    /**
     * GET / : Liste réactive de tous les livres (MongoDB)
     */
    @GetMapping
    public Flux<BookDocument> getAllBooks() {
        return bookDocumentRepository.findAll();
    }

    /**
     * GET /{id} : Détails d'un livre par ID (MongoDB)
     */
    @GetMapping("/{id}")
    public Mono<BookDocument> getBookById(@PathVariable String id) {
        return bookDocumentRepository.findById(id);
    }

    /**
     * GET /isbn/{isbn} : Recherche par ISBN (MongoDB)
     */
    @GetMapping("/isbn/{isbn}")
    public Mono<BookDocument> getBookByIsbn(@PathVariable String isbn) {
        return bookDocumentRepository.findByIsbn(isbn);
    }

    /**
     * POST / : Ajouter un livre (MongoDB)
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<BookDocument> createBook(@RequestBody BookDocument book) {
        return bookDocumentRepository.save(book);
    }

    /**
     * DELETE /{id} : Supprimer un livre (MongoDB)
     */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public Mono<Void> deleteBook(@PathVariable String id) {
        return bookDocumentRepository.deleteById(id);
    }
}
