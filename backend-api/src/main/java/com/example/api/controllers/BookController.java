package com.example.api.controllers;

import com.example.api.domain.Book;
import com.example.api.dto.BookRequest;
import jakarta.validation.Valid;

import com.example.api.services.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService service;

    /// # BookController
    /// REST Controller that handles CRUD operations for `Book` entities.
    ///
    /// @param service the service layer that contains the business logic.
    public BookController(BookService service) {
        this.service = service;
    }

    /// ## GET /api/books
    /// Retrieves a list of all stored books.
    ///
    /// @Returns `List<Book>`: a list of all books in the database.
    @GetMapping
    public List<Book> getAll() {
        return service.findAll();
    }

    /// ## GET /api/books/{id}
    /// Retrieves a single book by its ID.
    ///
    /// @param id (`String`): unique identifier of the book.
    ///
    /// @Returns
    /// - `200 OK`: if the book is found.
    /// - `404 Not Found`: if the book does not exist.
    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable String id) {
        Book b = service.findById(id);
        return (b != null) ? ResponseEntity.ok(b) : ResponseEntity.notFound().build();
    }

    /// ## POST /api/books
    /// Creates a new book from the request body.
    ///
    /// @param b (`BookRequest`): book data sent by the client.
    ///
    /// @Returns
    /// - `200 OK`: newly created book with generated ID.
    @PostMapping
    public ResponseEntity<Book> create(@Valid @RequestBody BookRequest b) {
        return ResponseEntity.ok(service.create(b));
    }

    /// ## PUT /api/books/{id}
    /// Updates an existing book.
    ///
    /// @param id (`String`): ID of the book to update.
    /// @param b (`BookRequest`): new data for the book.
    ///
    /// @Returns
    /// - `200 OK`: updated book.
    /// - `404 Not Found`: if the book does not exist.
    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable String id, @Valid @RequestBody BookRequest b) {
        Book updated = service.update(id, b);
        return (updated != null) ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    /// ## DELETE /api/books/{id}
    /// Deletes a book by its ID.
    ///
    /// @param id (`String`): ID of the book to delete.
    ///
    /// @Returns
    /// - `204 No Content`: if the deletion was successful.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
