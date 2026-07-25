package br.com.ecommer.adapter.out.broker;

import br.com.ecommer.application.port.out.OutboxRepositoryPort;
import br.com.ecommer.domain.OutboxEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRead {

    private static final int BATCH_SIZE = 100;

    private final KafkaTemplate kafkaTemplate;
    private final OutboxRepositoryPort outboxRepositoryPort;

    @Scheduled(fixedDelayString = "${outbox.relay.fixed-delay-ms:500}")
    public void readPendingEvents() {
        for (OutboxEvent ev : this.outboxRepositoryPort.findUnpressedBatch(BATCH_SIZE)){
            publishEvent(ev);
        }
    }

    private void publishEvent(OutboxEvent event) {
        try {
            this.kafkaTemplate.send(event.topic(), event.eventId().toString(),event.payload()).get();
            this.outboxRepositoryPort.markProcessedEvent(event.eventId());
        }catch (Exception e) {
            log.warn("Failed o send event to topic");
        }
    }

}
