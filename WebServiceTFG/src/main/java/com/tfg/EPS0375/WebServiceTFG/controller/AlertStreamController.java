package com.tfg.EPS0375.WebServiceTFG.controller;

import com.tfg.EPS0375.WebServiceTFG.service.alert.AlertEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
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
}
