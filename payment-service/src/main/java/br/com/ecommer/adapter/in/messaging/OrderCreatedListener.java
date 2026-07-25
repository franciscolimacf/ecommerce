package br.com.ecommer.adapter.in.messaging;

import br.com.ecommer.application.port.in.PaymentServiceUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OrderCreatedListener {

    private final PaymentServiceUseCase processPaymentUseCase;

    @KafkaListener(topics = "v1.orders-created", groupId = "payment-service")
    public void onOrderCreated(OrderCreatedEvent event) {
        processPaymentUseCase.processPayment(
                new ProcessPaymentUseCase.ProcessPaymentCommand(event.orderId(), event.tenantId(), event.totalAmount()));
    }
}