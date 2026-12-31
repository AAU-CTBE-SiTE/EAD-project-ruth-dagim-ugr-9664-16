package com.library.loan;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    @PutMapping("/api/copies/{id}/reserve")
    void reserve(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);

    @PutMapping("/api/copies/{id}/borrow")
    void borrow(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);

    @PutMapping("/api/copies/{id}/return")
    void giveBack(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);
}