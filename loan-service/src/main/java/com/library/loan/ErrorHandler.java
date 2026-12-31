package com.library.loan;

import feign.FeignException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ErrorHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(FeignException.class)
    public ProblemDetail catalogError(FeignException e) {
        if (e.status() == 409) {
            return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "That copy is not available");
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE,
                "Catalog service is not available, try again");
    }
}