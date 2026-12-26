package com.nexora.exception;

import com.nexora.dto.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessExceptions.NotFound.class)
  ResponseEntity<?> notFound(RuntimeException e) {
    return ResponseEntity.status(404).body(ApiResponse.error(e.getMessage()));
  }

  @ExceptionHandler({
    BusinessExceptions.Conflict.class,
    BusinessExceptions.InsufficientStock.class,
    IllegalStateException.class,
    DataIntegrityViolationException.class,
  })
  ResponseEntity<?> conflict(Exception e) {
    return ResponseEntity.status(409).body(
      ApiResponse.error(
        e instanceof DataIntegrityViolationException
          ? "A resource conflicts with existing data"
          : e instanceof IllegalStateException
            ? "Invalid state transition"
            : e.getMessage()
      )
    );
  }

  @ExceptionHandler({
    BusinessExceptions.Forbidden.class,
    AccessDeniedException.class,
  })
  ResponseEntity<?> forbidden(Exception e) {
    return ResponseEntity.status(403).body(
      ApiResponse.error("You are not allowed to perform this operation")
    );
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ResponseEntity<?> invalid(MethodArgumentNotValidException e) {
    String m = e
      .getBindingResult()
      .getFieldErrors()
      .stream()
      .map(x -> x.getField() + ": " + x.getDefaultMessage())
      .collect(Collectors.joining("; "));
    return ResponseEntity.badRequest().body(ApiResponse.error(m));
  }

  @ExceptionHandler(
    org.springframework.security.core.AuthenticationException.class
  )
  ResponseEntity<?> unauthenticated(Exception e) {
    return ResponseEntity.status(401).body(
      ApiResponse.error("Invalid email or password")
    );
  }

  @ExceptionHandler(ConstraintViolationException.class)
  ResponseEntity<?> constraint(Exception e) {
    return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
  }

  @ExceptionHandler(Exception.class)
  ResponseEntity<?> unexpected(Exception e) {
    return ResponseEntity.status(500).body(
      ApiResponse.error("An unexpected server error occurred")
    );
  }

  @ExceptionHandler({
    IllegalArgumentException.class,
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class,
    org.springframework.data.mapping.PropertyReferenceException.class,
  })
  ResponseEntity<?> badInput(Exception e) {
    return ResponseEntity.badRequest().body(
      ApiResponse.error("Invalid request parameter or body")
    );
  }
}
