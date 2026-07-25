package br.com.ecommer.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Payment(
        UUID id,
        UUID orderId,
        String tenantId,
        BigDecimal amount,
        PaymentOutcome outcome,
        Instant processedAt
) {

    public static Payment of(UUID orderId, String tenantId, BigDecimal amount, PaymentOutcome outcome) {
        return new Payment(UUID.randomUUID(), orderId, tenantId, amount, outcome, Instant.now());
    }
}