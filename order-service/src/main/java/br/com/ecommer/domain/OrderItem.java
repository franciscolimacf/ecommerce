package br.com.ecommer.domain;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record OrderItem(
        String productId,
        int quantity,
        BigDecimal unitPrice
) {

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}