package com.library.catalog;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/books/{bookId}/copies")
public class CopyController {

    record CopyResponse(Long id, Long bookId, String status) {
        static CopyResponse from(BookCopy c) {
            return new CopyResponse(c.getId(), c.getBookId(), c.getStatus().name());
        }
    }

    private final BookCopyRepository copies;
    private final BookRepository books;

    public CopyController(BookCopyRepository copies, BookRepository books) {
        this.copies = copies;
        this.books = books;
    }

    @GetMapping
    public List<CopyResponse> list(@PathVariable Long bookId) {
        return copies.findByBook_Id(bookId).stream().map(CopyResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CopyResponse add(@PathVariable Long bookId) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        return CopyResponse.from(copies.save(new BookCopy(book)));
    }
}