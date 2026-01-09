// com/example/api/domain/Book.java
package com.example.api.domain;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Document(collection = "books")
@CompoundIndexes({
        @CompoundIndex(name = "uniq_title_author_norm",
                def = "{ 'titleNorm': 1, 'authorNorm': 1, 'year': 1 }",
                unique = true)
})
public class Book {

    @Id
    private String id;
    private String title;
    private String author;
    private Integer year;

    /// Normalized keys (lowercased/trimmed/spaces collapsed) for unique constraint
    @JsonIgnore
    private String titleNorm;

    @JsonIgnore
    private String authorNorm;

    public Book() {}

    public Book(String title, String author, Integer year) {
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getYear() { return year; }
    public String getTitleNorm() { return titleNorm; }
    public String getAuthorNorm() { return authorNorm; }

    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setYear(Integer year) { this.year = year; }
    public void setTitleNorm(String titleNorm) { this.titleNorm = titleNorm; }
    public void setAuthorNorm(String authorNorm) { this.authorNorm = authorNorm; }
}
