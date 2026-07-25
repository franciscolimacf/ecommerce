package br.com.ecommer.adapter.out.db;

import br.com.ecommer.application.port.out.OutboxRepositoryPort;
import br.com.ecommer.domain.OutboxEvent;
import br.com.ecommer.utils.ModelMapperConvert;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.internal.constraintvalidators.hv.EANValidator;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

import static java.util.stream.Collectors.toList;

@Component
@RequiredArgsConstructor
public class OutboxPersistenceAdapter implements OutboxRepositoryPort {

    private final OutboxRepository outboxRepository;
    private final ModelMapperConvert modelMapperConverter;

    @Override
    public OutboxEvent save(OutboxEvent outboxEvent) {
        var entityOutbox = (OutboxEntity) this.modelMapperConverter.convertObject(outboxEvent, OutboxEntity.class);
        var entitySaved = this.outboxRepository.save(entityOutbox);

        return (OutboxEvent) this.modelMapperConverter.convertObject(entitySaved, OutboxEvent.class);
    }

    @Override
    public void markProcessedEvent(UUID eventId) {
        this.outboxRepository.findById(eventId).ifPresent(entity -> {
            entity.setProcessed(true);
            this.outboxRepository.save(entity);
        });
    }
    @Override
    public List<OutboxEvent> findUnpressedBatch(int limit) {
        return this.outboxRepository.findByProcessedFalseOrderByCreatedAtAsc(Limit.of(limit))
                .stream().map(entity ->
                        (OutboxEvent) this.modelMapperConverter
                                .convertObject(entity, OutboxEvent.class)).toList();
    }
}
