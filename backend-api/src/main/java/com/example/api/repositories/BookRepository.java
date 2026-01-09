package com.example.api.repositories;

import com.example.api.domain.Book;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

/// To avoid raw queries
@Repository
public interface BookRepository extends MongoRepository<Book, String> {
    boolean existsByTitleNormAndAuthorNormAndYear(String titleNorm, String authorNorm, Integer year);


}
