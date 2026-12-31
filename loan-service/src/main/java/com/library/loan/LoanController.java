package com.library.loan;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    record ReserveRequest(@NotNull Long copyId) {}

    record LoanResponse(Long id, String username, Long copyId, String status,
                        LocalDate dueDate, boolean overdue, long fine, boolean finePaid) {
        static LoanResponse from(Loan l) {
            boolean overdue = l.getStatus() == Loan.Status.BORROWED
                    && l.getDueDate().isBefore(LocalDate.now());
            return new LoanResponse(l.getId(), l.getUsername(), l.getCopyId(), l.getStatus().name(),
                    l.getDueDate(), overdue, l.getFine(), l.isFinePaid());
        }
    }

    private final LoanRepository loans;
    private final CatalogClient catalog;

    public LoanController(LoanRepository loans, CatalogClient catalog) {
        this.loans = loans;
        this.catalog = catalog;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public LoanResponse reserve(@Valid @RequestBody ReserveRequest request,
                                @AuthenticationPrincipal Jwt jwt,
                                @RequestHeader("Authorization") String token) {
        Long userId = jwt.getClaim("userId");
        if (loans.countByUserIdAndStatusNot(userId, Loan.Status.RETURNED) >= 3) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You can only have 3 books");
        }
        catalog.reserve(request.copyId(), token);
        return LoanResponse.from(loans.save(new Loan(userId, jwt.getSubject(), request.copyId())));
    }

    @PutMapping("/{id}/borrow")
    @Transactional
    public LoanResponse borrow(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        Loan loan = find(id, Loan.Status.RESERVED);
        catalog.borrow(loan.getCopyId(), token);
        loan.borrow();
        return LoanResponse.from(loan);
    }

    @PutMapping("/{id}/return")
    @Transactional
    public LoanResponse giveBack(@PathVariable Long id, @RequestHeader("Authorization") String token) {
        Loan loan = find(id, Loan.Status.BORROWED);
        catalog.giveBack(loan.getCopyId(), token);
        loan.giveBack();
        return LoanResponse.from(loan);
    }

    @PutMapping("/{id}/pay")
    @Transactional
    public LoanResponse pay(@PathVariable Long id) {
        Loan loan = find(id, Loan.Status.RETURNED);
        if (loan.getFine() == 0 || loan.isFinePaid()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No fine to pay");
        }
        loan.payFine();
        return LoanResponse.from(loan);
    }

    @GetMapping("/mine")
    public Page<LoanResponse> mine(@AuthenticationPrincipal Jwt jwt, Pageable pageable) {
        Long userId = jwt.getClaim("userId");
        return loans.findByUserId(userId, pageable).map(LoanResponse::from);
    }

    // staff only: all loans, with an optional status filter
    @GetMapping
    public Page<LoanResponse> all(@RequestParam(required = false) Loan.Status status, Pageable pageable) {
        Page<Loan> page = status == null ? loans.findAll(pageable) : loans.findByStatus(status, pageable);
        return page.map(LoanResponse::from);
    }

    private Loan find(Long id, Loan.Status expected) {
        Loan loan = loans.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan not found"));
        if (loan.getStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Loan is not " + expected);
        }
        return loan;
    }
}