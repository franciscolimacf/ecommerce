package br.com.ecommer.adapter.out.db;

import br.com.ecommer.application.port.out.OrderRepositoryPort;
import br.com.ecommer.domain.Order;
import br.com.ecommer.utils.ModelMapperConvert;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderRepository orderRepository;
    private final ModelMapperConvert modelMapperConverter;

    @Override
    public Order save(Order orderDomain) {

        var entity = OrderEntity
                .builder()
                .status(orderDomain.status())
                .createdAt(orderDomain.createdAt())
                .tenantId(orderDomain.tenantId())
                .customerId(orderDomain.customerId())
                .totalAmount(orderDomain.totalAmount())
                .itemsJson(orderDomain.items().toString())
                .deliveryAddressJson(orderDomain.deliveryAddress().toString())
                .build();

        var entitySaved = this.orderRepository.save(entity);
        

        return (Order) this.modelMapperConverter.convertObject(entitySaved, Order.class);

    }
}
