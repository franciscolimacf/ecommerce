package br.com.ecommer.application.service;

import br.com.ecommer.application.port.in.PaymentServiceUseCase;
import org.springframework.stereotype.Service;

@Service
public class PaymentService implements PaymentServiceUseCase {
    @Override
    public void processPayment(ProcessPaymentCommand command) {

        System.out.println(command.toString());


    }
}
