package br.com.ecommer.domain;

public record DeliveryAddress(
        String street,
        String number,
        String city,
        String state,
        String zipCode
) {
}