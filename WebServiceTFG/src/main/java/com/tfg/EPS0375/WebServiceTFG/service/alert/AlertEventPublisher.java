package com.tfg.EPS0375.WebServiceTFG.service.alert;

import com.tfg.EPS0375.WebServiceTFG.service.alert.dto.AlertEventDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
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
    private final long timeoutMs;

    public AlertEventPublisher(@Value("${alert.sse.timeout-ms}") long timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public SseEmitter subscribe() {
        String subscriberId = UUID.randomUUID().toString();
        SseEmitter emitter = new SseEmitter(timeoutMs);
        subscribers.put(subscriberId, emitter);
        emitter.onCompletion(() -> subscribers.remove(subscriberId));
        emitter.onTimeout(() -> subscribers.remove(subscriberId));
        emitter.onError(error -> subscribers.remove(subscriberId));
        try {
            emitter.send(SseEmitter.event()
                    .name("subscribed")
                    .data(subscriberId));
        } catch (IOException | IllegalStateException exception) {
            subscribers.remove(subscriberId, emitter);
            emitter.completeWithError(exception);
            throw new IllegalStateException("Could not initialize alert subscription", exception);
        }
        return emitter;
    }

    public boolean unsubscribe(String subscriberId) {
        SseEmitter emitter = subscribers.remove(subscriberId);
        if (emitter == null) {
            return false;
        }
        emitter.complete();
        return true;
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
