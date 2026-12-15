package com.klyn.shared;

import java.time.Instant;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiErrorHandler {
  @ExceptionHandler(ApiException.class)
  ResponseEntity<ErrorResponse> api(ApiException e) {
    return ResponseEntity.status(e.status()).body(new ErrorResponse(e.code(), e.getMessage(), Instant.now().toString()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e) {
    String msg = e.getBindingResult().getFieldErrors().stream()
        .findFirst().map(f -> f.getField() + ": " + f.getDefaultMessage())
        .orElse("invalid request");
    return ResponseEntity.badRequest().body(new ErrorResponse("VALIDATION_ERROR", msg, Instant.now().toString()));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  ResponseEntity<ErrorResponse> unreadable(HttpMessageNotReadableException e) {
    return ResponseEntity.badRequest().body(new ErrorResponse("VALIDATION_ERROR", "invalid JSON body", Instant.now().toString()));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<ErrorResponse> badArg(IllegalArgumentException e) {
    return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_ARGUMENT", e.getMessage(), Instant.now().toString()));
  }

  public record ErrorResponse(String code, String message, String timestamp) {}
}
