package com.library.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/copies/{id}")
public class CopyStatusController {
    private final BookCopyRepository copies;

    public CopyStatusController(BookCopyRepository copies) {
        this.copies = copies;
    }
    record CopyInfo(Long id, String title) {}

    // tells other services which book a copy belongs to
    @GetMapping
    public CopyInfo info(@PathVariable Long id) {
        BookCopy copy = copies.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Copy not found"));
        return new CopyInfo(copy.getId(), copy.getTitle());
    }
    @PutMapping("/reserve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reserve(@PathVariable Long id) {
        change(id, BookCopy.Status.AVAILABLE, BookCopy.Status.RESERVED);
    }

    @PutMapping("/borrow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrow(@PathVariable Long id) {
        change(id, BookCopy.Status.RESERVED, BookCopy.Status.BORROWED);
    }

    @PutMapping("/return")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void giveBack(@PathVariable Long id) {
        change(id, BookCopy.Status.BORROWED, BookCopy.Status.AVAILABLE);
    }

    private void change(Long id, BookCopy.Status from, BookCopy.Status to) {
        if (copies.changeStatus(id, from, to) == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Copy is not " + from);
        }
    }
}