package br.com.ecommer.application.port.out;

import br.com.ecommer.domain.OutboxEvent;

import java.util.List;
import java.util.UUID;

public interface OutboxRepositoryPort {

    OutboxEvent save(OutboxEvent outboxEvent);

    void markProcessedEvent(UUID eventId);

    List<OutboxEvent> findUnpressedBatch(int limit);
}
