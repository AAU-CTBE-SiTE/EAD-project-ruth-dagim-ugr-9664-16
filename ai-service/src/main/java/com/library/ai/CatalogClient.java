package com.library.ai;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "catalog-service")
public interface CatalogClient {
    record CopyInfo(Long id, String title) {}

    @GetMapping("/api/copies/{id}")
    CopyInfo copy(@PathVariable("id") Long id, @RequestHeader("Authorization") String token);
}