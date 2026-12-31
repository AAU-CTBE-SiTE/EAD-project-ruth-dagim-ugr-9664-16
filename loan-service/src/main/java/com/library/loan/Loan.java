package com.library.loan;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Loan {
    public enum Status { RESERVED, BORROWED, RETURNED }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private String username;
    private Long copyId;
    @Enumerated(EnumType.STRING)
    private Status status = Status.RESERVED;
    private LocalDate dueDate;
    private long fine;
    private boolean finePaid;

    protected Loan() {}

    public Loan(Long userId, String username, Long copyId) {
        this.userId = userId;
        this.username = username;
        this.copyId = copyId;
    }

    public void borrow() {
        status = Status.BORROWED;
        dueDate = LocalDate.now().plusDays(14);
    }

    public void giveBack() {
        long lateDays = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        if (lateDays > 0) fine = lateDays * 5;   // 5 birr per late day
        status = Status.RETURNED;
    }

    public void payFine() { finePaid = true; }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public Long getCopyId() { return copyId; }
    public Status getStatus() { return status; }
    public LocalDate getDueDate() { return dueDate; }
    public long getFine() { return fine; }
    public boolean isFinePaid() { return finePaid; }
}