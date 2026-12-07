package com.tfg.EPS0375.WebServiceTFG.controller.exception;

import com.tfg.EPS0375.WebServiceTFG.service.image.exception.ImageFormatMismatchException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ImageFormatMismatchException.class)
    public ResponseEntity<String> handleImageFormatMismatch(ImageFormatMismatchException exception) {
        return ResponseEntity.badRequest().body(exception.getMessage());
    }
}
