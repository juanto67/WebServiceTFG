package com.tfg.EPS0375.WebServiceTFG.service.alert;

import com.tfg.EPS0375.WebServiceTFG.service.alert.dto.AlertEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
@Service
public class AlertEventPublisher {
    private final ConcurrentMap<String, SseEmitter> subscribers = new ConcurrentHashMap<>();

    public SseEmitter subscribe() {
        String subscriberId = UUID.randomUUID().toString();
        SseEmitter emitter = new SseEmitter(30 * 60 * 1000L);
        subscribers.put(subscriberId, emitter);
        emitter.onCompletion(() -> subscribers.remove(subscriberId));
        emitter.onTimeout(() -> subscribers.remove(subscriberId));
        emitter.onError(error -> subscribers.remove(subscriberId));
        return emitter;
    }

    public void publish(AlertEventDto alertEvent) {
        subscribers.forEach((subscriberId, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("alert").data(alertEvent));
            } catch (IOException | IllegalStateException exception) {
                subscribers.remove(subscriberId, emitter);
                emitter.completeWithError(exception);
                log.warn("Could not deliver alert event to subscriber {}", subscriberId, exception);
            }
        });
    }
}
