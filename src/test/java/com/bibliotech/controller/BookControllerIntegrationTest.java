package com.bibliotech.controller;

import com.bibliotech.model.entity.User;
import com.bibliotech.model.enums.Role;
import com.bibliotech.repository.BookRepository;
import com.bibliotech.repository.UserRepository;
import com.bibliotech.security.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Tests d'intégration - BookController")
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    private String adminToken;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        userRepository.deleteAll();

        // Créer un utilisateur ADMIN pour les tests
        User admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .email("admin@bibliotech.com")
                .role(Role.ADMIN)
                .build();
        userRepository.save(admin);

        // Générer un token JWT admin
        org.springframework.security.core.userdetails.User userDetails =
                new org.springframework.security.core.userdetails.User(
                        "admin", admin.getPassword(),
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
        adminToken = jwtUtil.generateToken(userDetails);
    }

    @Test
    @DisplayName("POST /api/v1/books - Créer un livre avec succès (201 Created)")
    void createBook_ValidPayload_Returns201() throws Exception {
        Map<String, Object> bookRequest = Map.of(
                "isbn", "978-2-1234-5678-0",
                "title", "Clean Code",
                "stockDisponible", 10,
                "authors", List.of(Map.of(
                        "name", "Robert C. Martin",
                        "biography", "Auteur et consultant en ingénierie logicielle"
                )),
                "categoryLabels", List.of("Programmation", "Bonnes Pratiques")
        );

        mockMvc.perform(post("/api/v1/books")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value("978-2-1234-5678-0"))
                .andExpect(jsonPath("$.title").value("Clean Code"))
                .andExpect(jsonPath("$.stockDisponible").value(10))
                .andExpect(jsonPath("$.authors[0].name").value("Robert C. Martin"));
    }

    @Test
    @DisplayName("POST /api/v1/books - ISBN déjà existant (400 Bad Request)")
    void createBook_DuplicateIsbn_Returns400() throws Exception {
        // Créer un premier livre
        Map<String, Object> bookRequest = Map.of(
                "isbn", "978-2-1234-5678-0",
                "title", "Clean Code",
                "stockDisponible", 10
        );

        mockMvc.perform(post("/api/v1/books")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isCreated());

        // Tenter de créer un second livre avec le même ISBN
        Map<String, Object> duplicateRequest = Map.of(
                "isbn", "978-2-1234-5678-0",
                "title", "Clean Code 2ème édition",
                "stockDisponible", 5
        );

        mockMvc.perform(post("/api/v1/books")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Un livre avec l'ISBN 978-2-1234-5678-0 existe déjà"));
    }

    @Test
    @DisplayName("POST /api/v1/books - Sans authentification (403 Forbidden)")
    void createBook_NoAuth_Returns403() throws Exception {
        Map<String, Object> bookRequest = Map.of(
                "isbn", "978-2-9999-0000-0",
                "title", "Test Book",
                "stockDisponible", 1
        );

        mockMvc.perform(post("/api/v1/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookRequest)))
                .andExpect(status().isForbidden());
    }
}
