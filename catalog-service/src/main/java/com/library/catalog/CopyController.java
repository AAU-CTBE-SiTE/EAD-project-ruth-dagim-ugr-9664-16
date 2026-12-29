package com.library.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books/{bookId}/copies")
public class CopyController {
    private final BookCopyRepository copies;
    private final BookRepository books;

    public CopyController(BookCopyRepository copies, BookRepository books) {
        this.copies = copies;
        this.books = books;
    }

    @GetMapping
    public List<BookCopy> list(@PathVariable Long bookId) {
        return copies.findByBookId(bookId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookCopy add(@PathVariable Long bookId) {
        if (!books.existsById(bookId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return copies.save(new BookCopy(bookId));
    }
}