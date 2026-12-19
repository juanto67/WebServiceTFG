package com.tfg.EPS0375.WebServiceTFG.controller.exception;

import com.tfg.EPS0375.WebServiceTFG.service.device.exception.DeviceNotFoundException;
import com.tfg.EPS0375.WebServiceTFG.service.image.exception.ImageFormatMismatchException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.io.UncheckedIOException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ImageFormatMismatchException.class)
    public ResponseEntity<String> handleImageFormatMismatch(ImageFormatMismatchException exception) {
        log.warn("Image format mismatch: {}", exception.getMessage());
        return ResponseEntity.badRequest().body(exception.getMessage());
    }

    @ExceptionHandler(DeviceNotFoundException.class)
    public ResponseEntity<String> handleDeviceNotFound(DeviceNotFoundException exception) {
        log.warn("Device not found: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(ResponseStatusException exception) {
        log.warn("Request failed with status {}: {}", exception.getStatusCode(), exception.getReason());
        return ResponseEntity.status(exception.getStatusCode()).body(exception.getReason());
    }

    @ExceptionHandler({IllegalStateException.class, UncheckedIOException.class})
    public ResponseEntity<String> handleInternalServiceException(RuntimeException exception) {
        log.error("Internal service error", exception);
        return ResponseEntity.internalServerError().body("Error interno del servidor");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<String> handleNoResourceFound(NoResourceFoundException exception) {
        log.debug("Static resource not found: {}", exception.getResourcePath());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Recurso no encontrado");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<String> handleUnexpectedException(Exception exception) {
        log.error("Unhandled request error", exception);
        return ResponseEntity.internalServerError().body("Error interno del servidor");
    }
}
