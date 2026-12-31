package com.library.loan;

import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {
    Page<Loan> findByUserId(Long userId, Pageable pageable);
    Page<Loan> findByStatus(Loan.Status status, Pageable pageable);
    long countByUserIdAndStatusNot(Long userId, Loan.Status status);
}