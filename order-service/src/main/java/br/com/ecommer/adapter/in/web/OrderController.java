package br.com.ecommer.adapter.in.web;

import br.com.ecommer.application.port.in.CreateOrderUseCase;
import br.com.ecommer.domain.DeliveryAddress;
import br.com.ecommer.domain.Order;
import br.com.ecommer.domain.OrderItem;
import br.com.ecommer.utils.Converter;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/orders")
@AllArgsConstructor
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final Converter converter;

    @PostMapping("/create")
    public ResponseEntity<CreateOrderResponse> createOrder(@RequestHeader("x-Tenant-ID") String tenantId,
                                      @Valid @RequestBody CreateOrderRequest createOrderRequest) {

        var deliveryRequest = converter.ConvertDeliveryRequestToDeliveryDomain(createOrderRequest.deliveryAddress());
        var itemsOrderRequest = converter.ConvertListItemRequestToListItemDomain(createOrderRequest.items());

        var orderId = createOrderUseCase.createOrderCommand( new CreateOrderUseCase.CreateOrderCommand(
                tenantId, createOrderRequest.customerId(),
                itemsOrderRequest, deliveryRequest));

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(new CreateOrderResponse(orderId));
    }
}
