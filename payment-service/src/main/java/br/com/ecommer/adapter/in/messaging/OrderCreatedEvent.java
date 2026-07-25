package br.com.ecommer.adapter.in.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OrderCreatedEvent(
        @JsonProperty("order_id") UUID orderId,
        @JsonProperty("tenant_id") String tenantId,
        @JsonProperty("total_amount") BigDecimal totalAmount
) {
}