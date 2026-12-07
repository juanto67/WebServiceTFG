package com.tfg.EPS0375.WebServiceTFG.controller.exception;

import com.tfg.EPS0375.WebServiceTFG.service.image.exception.ImageFormatMismatchException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ImageFormatMismatchException.class)
    public ResponseEntity<String> handleImageFormatMismatch(ImageFormatMismatchException exception) {
        log.warn("Image format mismatch: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException exception) {
        log.warn("Request failed with status {}: {}", exception.getStatusCode(), exception.getReason());
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleUnexpectedException(Exception exception) {
        log.error("Unhandled request error", exception);
        return ResponseEntity.internalServerError().body("Error interno del servidor");
    }
}
