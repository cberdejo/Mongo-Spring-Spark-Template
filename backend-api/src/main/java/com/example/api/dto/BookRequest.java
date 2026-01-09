// com/example/api/dto/BookRequest.java
package com.example.api.dto;

import com.example.api.validation.NotFutureYear;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public class BookRequest {
    /// Title (non-blank)
    @NotBlank(message = "title must not be blank")
    private String title;

    /// Author (non-blank)
    @NotBlank(message = "author must not be blank")
    private String author;

    /// Year (>= 0; el límite futuro lo comprobamos en servicio con Year.now())
    @PositiveOrZero(message = "year must be >= 0")
    @NotFutureYear
    private Integer year;


    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getYear() { return year; }

    public void setTitle(String title) { this.title = title; }
    public void setAuthor(String author) { this.author = author; }
    public void setYear(Integer year) { this.year = year; }
}
