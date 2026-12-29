package com.library.catalog;

import jakarta.persistence.*;

@Entity
public class BookCopy {
    public enum Status { AVAILABLE, RESERVED, BORROWED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long bookId;
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    protected BookCopy() {}

    public BookCopy(Long bookId) {
        this.bookId = bookId;
    }

    public Long getId() { return id; }
    public Long getBookId() { return bookId; }
    public Status getStatus() { return status; }
}