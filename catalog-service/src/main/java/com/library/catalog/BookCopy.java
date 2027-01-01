package com.library.catalog;

import jakarta.persistence.*;

@Entity
public class BookCopy {
    public enum Status { AVAILABLE, RESERVED, BORROWED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)   // many copies belong to one book
    private Book book;
    @Enumerated(EnumType.STRING)
    private Status status = Status.AVAILABLE;

    protected BookCopy() {}

    public BookCopy(Book book) {
        this.book = book;
    }

    public Long getId() { return id; }
    public Long getBookId() { return book.getId(); }
    public String getTitle() { return book.getTitle(); }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}