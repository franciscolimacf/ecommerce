package br.com.ecommer.adapter.out.db;

import br.com.ecommer.application.port.out.OrderRepositoryPort;
import br.com.ecommer.domain.Order;
import br.com.ecommer.utils.Converter;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@AllArgsConstructor
public class OrderPersistenceAdapter implements OrderRepositoryPort {

    private final OrderRepository orderRepository;
    private final Converter converter;

    @Override
    public Order save(Order orderDomain) {

        var entity = converter.ConvertOrderDomainToOrderEntity(orderDomain);
        var entitySaved = this.orderRepository.save(entity);
        

        return converter.ConvertOrderEntityToOrderDomain(entitySaved);

    }
}
