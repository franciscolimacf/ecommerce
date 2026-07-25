package br.com.ecommer.application.service;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderCreatedEventPayload(
        @JsonProperty("event_id") UUID eventId,
        @JsonProperty("event_type") String eventType,
        @JsonProperty("timestamp") Instant timestamp,
        @JsonProperty("tenant_id") String tenantId,
        @JsonProperty("order_id") UUID orderId,
        @JsonProperty("total_amount") BigDecimal totalAmount,
        @JsonProperty("items") List<Item> items
) {

    public record Item(
            @JsonProperty("product_id") String productId,
            @JsonProperty("quantity") int quantity
    ) {
    }
}