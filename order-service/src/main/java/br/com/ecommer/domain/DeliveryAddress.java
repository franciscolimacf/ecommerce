package br.com.ecommer.domain;

import lombok.Builder;

@Builder
public record DeliveryAddress(
        String street,
        String number,
        String city,
        String state,
        String zipCode
) {
}