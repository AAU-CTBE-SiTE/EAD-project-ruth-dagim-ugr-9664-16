package com.library.catalog;

import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final BookRepository books;

    public BookController(BookRepository books) {
        this.books = books;
    }

    @GetMapping
    public Page<Book> search(@RequestParam(defaultValue = "") String q, Pageable pageable) {
        return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Book add(@Valid @RequestBody Book book) {
        return books.save(book);
    }
}