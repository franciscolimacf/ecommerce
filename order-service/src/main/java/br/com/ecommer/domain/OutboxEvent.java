package br.com.ecommer.domain;

import java.time.Instant;
import java.util.UUID;

public record OutboxEvent(
   UUID eventId,
   String eventType,
   String topic,
   String payload,
   Instant createAt,
   boolean processed
) {

    public static OutboxEvent pending(String eventType, String topic,
                                      String payload) {
        return new OutboxEvent(UUID.randomUUID(), eventType, topic, payload, Instant.now(), false);
    }
}
