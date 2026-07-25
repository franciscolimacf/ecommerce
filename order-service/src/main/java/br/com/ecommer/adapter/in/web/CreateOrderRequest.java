package br.com.ecommer.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record CreateOrderRequest(
        @JsonProperty("customer_id") @NotBlank String customerId,
        @JsonProperty("items") @NotEmpty @Valid List<ItemRequest> items,
        @JsonProperty("delivery_address") @NotNull @Valid DeliveryAddressRequest deliveryAddress
) {

    public record ItemRequest(
            @JsonProperty("product_id") @NotBlank String productId,
            @JsonProperty("quantity") @Min(1) int quantity,
            @JsonProperty("unit_price") @NotNull @DecimalMin(value = "0.0", inclusive = false) BigDecimal unitPrice
    ) {
    }

    public record DeliveryAddressRequest(
            @JsonProperty("street") @NotBlank String street,
            @JsonProperty("number") @NotBlank String number,
            @JsonProperty("city") @NotBlank String city,
            @JsonProperty("state") @NotBlank String state,
            @JsonProperty("zip_code") @NotBlank String zipCode
    ) {
    }
}