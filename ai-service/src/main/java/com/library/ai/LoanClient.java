package com.library.ai;

import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "loan-service")
public interface LoanClient {
    record Loan(Long copyId, String status, LocalDate dueDate, long fine, boolean finePaid) {}
    record LoanPage(List<Loan> content) {}

    @GetMapping("/api/loans/mine")
    LoanPage mine(@RequestHeader("Authorization") String token,
                  @RequestParam("size") int size, @RequestParam("sort") String sort);
}