package br.com.ecommer.utils;

import br.com.ecommer.adapter.in.web.CreateOrderRequest;
import br.com.ecommer.adapter.out.db.OrderEntity;
import br.com.ecommer.adapter.out.db.OutboxEntity;
import br.com.ecommer.domain.DeliveryAddress;
import br.com.ecommer.domain.Order;
import br.com.ecommer.domain.OrderItem;
import br.com.ecommer.domain.OutboxEvent;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Component
public class Converter {

    private static final Pattern ORDER_ITEM_PATTERN = Pattern.compile(
            "OrderItem\\[productId=(.*?), quantity=(.*?), unitPrice=(.*?)\\]"
    );

    private static final Pattern DELIVERY_ADDRESS_PATTERN = Pattern.compile(
            "DeliveryAddress\\[street=(.*?), number=(.*?), city=(.*?), state=(.*?), zipCode=(.*?)\\]"
    );

    public List<OrderItem> ConvertListItemRequestToListItemDomain(List<CreateOrderRequest.ItemRequest> itemsRequest){
        return itemsRequest.stream()
                .map(this::ConvertItemRequestToItemDomain).toList();
    }

    public OrderItem ConvertItemRequestToItemDomain(CreateOrderRequest.ItemRequest itemRequest){

        return OrderItem.builder()
                .productId(itemRequest.productId())
                .quantity(itemRequest.quantity())
                .unitPrice(itemRequest.unitPrice())
                .build();
    }

    public DeliveryAddress ConvertDeliveryRequestToDeliveryDomain(CreateOrderRequest.DeliveryAddressRequest deliveryRequest){

        return DeliveryAddress.builder()
                .street(deliveryRequest.street())
                .number(deliveryRequest.number())
                .city(deliveryRequest.city())
                .state(deliveryRequest.state())
                .zipCode(deliveryRequest.zipCode())
                .build();
    }

    public OrderEntity ConvertOrderDomainToOrderEntity(Order orderDomain){

        return OrderEntity
                .builder()
                .status(orderDomain.status())
                .createdAt(orderDomain.createdAt())
                .tenantId(orderDomain.tenantId())
                .customerId(orderDomain.customerId())
                .totalAmount(orderDomain.totalAmount())
                .itemsJson(orderDomain.items().toString())
                .deliveryAddressJson(orderDomain.deliveryAddress().toString())
                .build();
    }

    public List<OrderItem> GetItemListFromString(String itemString){
        List<OrderItem> items = new ArrayList<>();
        Matcher matcher = ORDER_ITEM_PATTERN.matcher(itemString);
        while (matcher.find()) {
            String productId = matcher.group(1);
            int quantity = Integer.parseInt(matcher.group(2));
            BigDecimal unitPrice = new BigDecimal(matcher.group(3));

            items.add(new OrderItem(productId, quantity, unitPrice));
        }

        if (items.isEmpty() && !itemString.equals("[]")) {
            throw new IllegalArgumentException("Nenhum OrderItem válido encontrado na String: " + itemString);
        }

        return items;
    }

    public DeliveryAddress GetDeliveryAddressFromString(String deliveryAddressString){
        Matcher matcher = DELIVERY_ADDRESS_PATTERN.matcher(deliveryAddressString);

        if (matcher.matches()) {
            String street = matcher.group(1);
            String number = matcher.group(2);
            String city = matcher.group(3);
            String state = matcher.group(4);
            String zipCode = matcher.group(5);

            return new DeliveryAddress(street, number, city, state, zipCode);
        }

        throw new IllegalArgumentException("Formato de String inválido para DeliveryAddress: " + deliveryAddressString);
    }

    public Order ConvertOrderEntityToOrderDomain(OrderEntity orderEntity){

        ObjectMapper mapper;

        var stringSemColchetes = orderEntity.getItemsJson().substring(1, orderEntity.getItemsJson().length() - 1);
        var itemsList = Arrays.stream(stringSemColchetes.split(", "))
                .map(String::trim)
                .collect(Collectors.toList());

        return Order.builder()
                .id(orderEntity.getId())
                .tenantId(orderEntity.getTenantId())
                .customerId(orderEntity.getCustomerId())
                .status(orderEntity.getStatus())
                .createdAt(orderEntity.getCreatedAt())
                .totalAmount(orderEntity.getTotalAmount())
                .items(GetItemListFromString(orderEntity.getItemsJson()))
                .deliveryAddress(GetDeliveryAddressFromString(orderEntity.getDeliveryAddressJson()))
                .build();
    }

    public OutboxEntity ConvertOutboxEventToOutboxEntity(OutboxEvent event){
        return OutboxEntity.builder()
                .eventType(event.eventType())
                .topic(event.topic())
                .payload(event.payload())
                .createdAt(event.createAt())
                .processed(event.processed())
                .build();
    }

    public OutboxEvent ConvertOutboxEntityToOutboxEvent(OutboxEntity entity){
        return OutboxEvent.builder()
                .eventId(entity.getEventId())
                .eventType(entity.getEventType())
                .topic(entity.getTopic())
                .payload(entity.getPayload())
                .createAt(entity.getCreatedAt())
                .processed(entity.isProcessed())
                .build();
    }

}
