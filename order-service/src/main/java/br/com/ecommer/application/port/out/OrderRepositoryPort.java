package br.com.ecommer.application.port.out;

import br.com.ecommer.domain.Order;

public interface OrderRepositoryPort {

    Order save(Order order);
}
