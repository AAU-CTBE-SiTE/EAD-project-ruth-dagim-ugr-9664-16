package com.library.catalog;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {

    // what the user sends
    record BookRequest(@NotBlank String title, @NotBlank String author, String category) {}

    // what we send back
    record BookResponse(Long id, String title, String author, String category) {
        static BookResponse from(Book b) {
            return new BookResponse(b.getId(), b.getTitle(), b.getAuthor(), b.getCategory());
        }
    }

    private final BookRepository books;

    public BookController(BookRepository books) {
        this.books = books;
    }

    @GetMapping
    public Page<BookResponse> search(@RequestParam(defaultValue = "") String q, Pageable pageable) {
        return books.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(q, q, pageable)
                .map(BookResponse::from);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookResponse add(@Valid @RequestBody BookRequest request) {
        Book book = new Book(request.title(), request.author(), request.category());
        return BookResponse.from(books.save(book));
    }
}