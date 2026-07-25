package br.com.ecommer.application.port.in;

import br.com.ecommer.domain.DeliveryAddress;
import br.com.ecommer.domain.OrderItem;

import java.util.List;
import java.util.UUID;

public interface CreateOrderUseCase {

    UUID createOrderCommand(CreateOrderCommand command);

    record CreateOrderCommand(
            String tenantId,
            String customerId,
            List<OrderItem> items,
            DeliveryAddress deliveryAddress
    ){}

}
