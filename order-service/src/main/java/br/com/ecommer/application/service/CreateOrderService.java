package br.com.ecommer.application.service;

import br.com.ecommer.application.port.in.CreateOrderUseCase;
import br.com.ecommer.application.port.out.OrderRepositoryPort;
import br.com.ecommer.application.port.out.OutboxRepositoryPort;
import br.com.ecommer.domain.Order;
import br.com.ecommer.domain.OrderItem;
import br.com.ecommer.domain.OutboxEvent;
import br.com.ecommer.utils.ModelMapperConvert;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CreateOrderService implements CreateOrderUseCase {

    private static final String ORDERS_CREATED_TOPIC = "v1.orders-created";

    private final OrderRepositoryPort orderRepositoryPort;
    private final OutboxRepositoryPort outboxRepositoryPort;
    private final ModelMapperConvert modelMapperConverter;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public UUID createOrderCommand(CreateOrderCommand command) {


        var order = Order.create(command.tenantId(), command.customerId(), command.items(), command.deliveryAddress());
        var entity = this.orderRepositoryPort.save(order);

        OutboxEvent event = OutboxEvent.pending("ORDER_CREATE",
                ORDERS_CREATED_TOPIC, serializerPayload(order));
        this.outboxRepositoryPort.save(event);

        return entity.id();
    }


    @SneakyThrows
    public String serializerPayload(Order order) {
        List<OrderCreatedEventPayload.Item> items = order.items().stream()
                .map(this::toPayloadItem).toList();

        OrderCreatedEventPayload payload = new OrderCreatedEventPayload(
                UUID.randomUUID(),
                "ORDER_CREATED",
                order.createdAt(),
                order.tenantId(),
                order.id(),
                order.totalAmount(),
                items
        );

        try {

            return this.objectMapper.writeValueAsString(payload);

        }catch (JacksonException e) {
            throw new IllegalStateException("failed to serializer");
        }
    }

    private OrderCreatedEventPayload.Item toPayloadItem(OrderItem orderItem) {
        return new OrderCreatedEventPayload.Item(orderItem.productId(),orderItem.quantity());
    }
}
