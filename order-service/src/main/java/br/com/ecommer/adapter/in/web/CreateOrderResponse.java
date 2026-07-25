package br.com.ecommer.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record CreateOrderResponse(
        @JsonProperty("order_id") UUID orderId
) {
}
