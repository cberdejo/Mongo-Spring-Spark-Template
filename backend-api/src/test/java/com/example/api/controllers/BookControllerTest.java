package com.example.api.controllers;

import com.example.api.domain.Book;
import com.example.api.dto.BookRequest;
import com.example.api.services.BookService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BookService bookService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /books should return list of books")
    void shouldReturnListOfBooks() throws Exception {
        Book book = new Book();
        book.setId("1");
        book.setTitle("Test Book");

        when(bookService.findAll()).thenReturn(List.of(book));

        mockMvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Book"));
    }

    @Test
    @DisplayName("GET /books/{id} should return book when found")
    void shouldReturnBookById() throws Exception {
        Book book = new Book();
        book.setId("1");
        book.setTitle("Test Book");

        when(bookService.findById("1")).thenReturn(book);

        mockMvc.perform(get("/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Book"));
    }

    @Test
    @DisplayName("GET /books/{id} should return 404 when not found")
    void shouldReturn404WhenBookNotFound() throws Exception {
        when(bookService.findById("99")).thenReturn(null);

        mockMvc.perform(get("/books/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("POST /books should create new book")
    void shouldCreateNewBook() throws Exception {
        BookRequest dto = new BookRequest();
        dto.setTitle("New Book");
        dto.setAuthor("Author");
        dto.setYear(2023);

        Book savedBook = new Book();
        savedBook.setId("1");
        savedBook.setTitle("New Book");
        savedBook.setAuthor("Author");
        savedBook.setYear(2023);

        when(bookService.create(any(BookRequest.class))).thenReturn(savedBook);

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New Book"));
    }

    @Test
    @DisplayName("POST /books should return 400 on invalid input")
    void shouldReturn400OnInvalidInput() throws Exception {
        BookRequest dto = new BookRequest(); // Missing title and author

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("PUT /books/{id} should update existing book")
    void shouldUpdateExistingBook() throws Exception {
        BookRequest dto = new BookRequest();
        dto.setTitle("Updated Book");
        dto.setAuthor("Updated Author");
        dto.setYear(2024);

        Book updatedBook = new Book();
        updatedBook.setId("1");
        updatedBook.setTitle("Updated Book");
        updatedBook.setAuthor("Updated Author");
        updatedBook.setYear(2024);

        when(bookService.update(eq("1"), any(BookRequest.class))).thenReturn(updatedBook);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/books/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Book"));
    }

    @Test
    @DisplayName("PUT /books/{id} should return 404 when book not found")
    void shouldReturn404WhenUpdatingNonExistentBook() throws Exception {
        BookRequest dto = new BookRequest();
        dto.setTitle("Updated Book");
        dto.setAuthor("Updated Author");
        dto.setYear(2024);

        when(bookService.update(eq("99"), any(BookRequest.class))).thenReturn(null);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /books/{id} should delete book")
    void shouldDeleteBook() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/books/1"))
                .andExpect(status().isNoContent());

        verify(bookService).delete("1");
    }
}
