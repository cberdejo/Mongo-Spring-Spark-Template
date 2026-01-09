package com.example.api.services;

import com.example.api.domain.Book;
import com.example.api.dto.BookRequest;
import com.example.api.repositories.BookRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    @DisplayName("Should return a list of books")
    void shouldReturnListOfBooks() {
        // Given
        Book book = new Book();
        book.setId("1");
        book.setTitle("Test Book");
        when(bookRepository.findAll()).thenReturn(List.of(book));

        // When
        List<Book> result = bookService.findAll();

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Test Book");
    }

    @Test
    @DisplayName("Should create a new book")
    void shouldCreateNewBook() {
        // Given
        BookRequest dto = new BookRequest();
        dto.setTitle("New Book");
        dto.setAuthor("Author");
        dto.setYear(2023);

        Book savedBook = new Book();
        savedBook.setId("1");
        savedBook.setTitle("New Book");
        savedBook.setAuthor("Author");
        savedBook.setYear(2023);

        when(bookRepository.existsByTitleNormAndAuthorNormAndYear(anyString(), anyString(), anyInt())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(savedBook);

        // When
        Book result = bookService.create(dto);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("1");
        assertThat(result.getTitle()).isEqualTo("New Book");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("Should find book by id")
    void shouldFindBookById() {
        // Given
        Book book = new Book();
        book.setId("1");
        when(bookRepository.findById("1")).thenReturn(Optional.of(book));

        // When
        Book result = bookService.findById("1");

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("1");
    }

    @Test
    @DisplayName("Should return null when book not found")
    void shouldReturnNullWhenBookNotFound() {
        // Given
        when(bookRepository.findById("99")).thenReturn(Optional.empty());

        // When
        Book result = bookService.findById("99");

        // Then
        assertThat(result).isNull();
    }

    @Test
    @DisplayName("Should throw DuplicateKeyException when book already exists")
    void shouldThrowDuplicateKeyExceptionWhenBookExists() {
        // Given
        BookRequest dto = new BookRequest();
        dto.setTitle("Existing Book");
        dto.setAuthor("Author");
        dto.setYear(2023);

        when(bookRepository.existsByTitleNormAndAuthorNormAndYear(anyString(), anyString(), anyInt())).thenReturn(true);

        // When/Then
        assertThatThrownBy(() -> bookService.create(dto))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class)
                .hasMessageContaining("book already exists");
    }

    @Test
    @DisplayName("Should update an existing book")
    void shouldUpdateExistingBook() {
        // Given
        Book existingBook = new Book();
        existingBook.setId("1");
        existingBook.setTitle("Old Title");
        existingBook.setAuthor("Old Author");
        existingBook.setYear(2020);

        BookRequest updateData = new BookRequest();
        updateData.setTitle("New Title");
        updateData.setAuthor("New Author");
        updateData.setYear(2023);

        Book updatedBook = new Book();
        updatedBook.setId("1");
        updatedBook.setTitle("New Title");
        updatedBook.setAuthor("New Author");
        updatedBook.setYear(2023);

        when(bookRepository.findById("1")).thenReturn(Optional.of(existingBook));
        when(bookRepository.save(any(Book.class))).thenReturn(updatedBook);

        // When
        Book result = bookService.update("1", updateData);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("New Title");
        assertThat(result.getAuthor()).isEqualTo("New Author");
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    @DisplayName("Should return null when updating non-existent book")
    void shouldReturnNullWhenUpdatingNonExistentBook() {
        // Given
        BookRequest updateData = new BookRequest();
        updateData.setTitle("New Title");
        updateData.setAuthor("New Author");
        updateData.setYear(2023);

        when(bookRepository.findById("99")).thenReturn(Optional.empty());

        // When
        Book result = bookService.update("99", updateData);

        // Then
        assertThat(result).isNull();
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("Should delete a book by id")
    void shouldDeleteBookById() {
        // Given
        String bookId = "1";

        // When
        bookService.delete(bookId);

        // Then
        verify(bookRepository).deleteById(bookId);
    }
}
