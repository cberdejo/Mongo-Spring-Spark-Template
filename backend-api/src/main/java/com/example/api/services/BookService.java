package com.example.api.services;

import com.example.api.domain.Book;
import com.example.api.dto.BookRequest;
import com.example.api.repositories.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;


/// # BookService
/// Service layer responsible for managing book business logic.
///
/// @fields
/// - `BookRepository`: provides access to the MongoDB `books` collection.
@Service
public class BookService {

    private final BookRepository repo;

    /// # Constructor
    ///
    /// @Param repo: provides access to the MongoDB `books` collection.
    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    /// ## Retrieve all books
    ///
    /// @Returns
    /// - A list of all stored books.
    public List<Book> findAll() { return repo.findAll(); }

    /// ## Find a book by ID
    ///
    /// @param id (`String`): book identifier.
    ///
    /// @Returns
    /// - Book instance if found, otherwise `null`.
    public Book findById(String id) { return repo.findById(id).orElse(null); }


    ///  function to normalize string, it is used to compare books
    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim().replaceAll("\\s+", " ");
        return t.toLowerCase();
    }



    /// ## Create a new book
    ///
    /// @param (`BookRequest`): book to be saved.
    ///
    /// @Returns
    /// - The created book instance.
    public Book create(BookRequest req) {

        // Build entity
        Book b = new Book();

        String titleTrim = req.getTitle().trim().replaceAll("\\s+", " ");
        String authorTrim = req.getAuthor().trim().replaceAll("\\s+", " ");
        b.setTitle(titleTrim);
        b.setAuthor(authorTrim);
        b.setYear(req.getYear());

        // Normalized keys for unique index
        b.setTitleNorm(norm(req.getTitle()));
        b.setAuthorNorm(norm(req.getAuthor()));

        // Pre-check
        if (repo.existsByTitleNormAndAuthorNormAndYear(b.getTitleNorm(), b.getAuthorNorm(), b.getYear())) {
            throw new DuplicateKeyException("book already exists (title+author)");
        }

        // Persist
        try {
            return repo.save(b);
        } catch (DuplicateKeyException dke) {
            throw new DuplicateKeyException("book already exists (title+author)");
        }

    }

    /// ## Update an existing book
    ///
    /// @param id (`String`): ID of the book to update.
    /// @param newData (`BookRequest`): updated book data.
    ///
    /// @Returns
    /// - Updated book if found, otherwise `null`.
    public Book update(String id, BookRequest newData) {
        return repo.findById(id).map(b -> {
            b.setTitle(newData.getTitle());
            b.setAuthor(newData.getAuthor());
            b.setYear(newData.getYear());
            return repo.save(b);
        }).orElse(null);
    }

    /// ## Delete a book by ID
    ///
    /// @param id (`String`): identifier of the book to delete.
    public void delete(String id) { repo.deleteById(id); }
}
