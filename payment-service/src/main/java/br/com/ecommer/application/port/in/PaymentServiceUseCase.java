package br.com.ecommer.application.port.in;

import java.math.BigDecimal;
import java.util.UUID;

public interface PaymentServiceUseCase {
    void processPayment(ProcessPaymentCommand command);

    record ProcessPaymentCommand(UUID orderId, String tenantId, BigDecimal totalAmount) {
    }
}
