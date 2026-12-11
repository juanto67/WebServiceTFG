package com.tfg.EPS0375.WebServiceTFG.controller;

import com.tfg.EPS0375.WebServiceTFG.service.alert.AlertEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/alerts")
public class AlertStreamController {
    private final AlertEventPublisher alertEventPublisher;

    public AlertStreamController(AlertEventPublisher alertEventPublisher) {
        this.alertEventPublisher = alertEventPublisher;
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeToAlerts() {
        return alertEventPublisher.subscribe();
    }

    @DeleteMapping("/stream/{subscriberId}")
    public ResponseEntity<Void> unsubscribeFromAlerts(@PathVariable String subscriberId) {
        if (!alertEventPublisher.unsubscribe(subscriberId)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
