package br.com.ecommer.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {

    private  UUID id;
    private  String tenantId;
    private  String customerId;
    private  List<OrderItem> items;
    private  DeliveryAddress deliveryAddress;
    private  BigDecimal totalAmount;
    private  Instant createdAt;
    private OrderStatus status;

    public Order(UUID id, String tenantId, String customerId, List<OrderItem> items,
                 DeliveryAddress deliveryAddress, OrderStatus status, Instant createdAt) {
        this.id = id;
        this.tenantId = tenantId;
        this.customerId = customerId;
        this.items = List.copyOf(items);
        this.deliveryAddress = deliveryAddress;
        this.status = status;
        this.createdAt = createdAt;
        this.totalAmount = this.items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public static Order create(String tenantId, String customerId, List<OrderItem> items,
                               DeliveryAddress deliveryAddress) {
        return new Order(UUID.randomUUID(), tenantId, customerId, items, deliveryAddress,
                OrderStatus.PENDING_PROCESSING, Instant.now());
    }

    /** Applies a payment-approved SAGA event; no-op if the order already left PENDING_PROCESSING. */
    public boolean approve() {
        if (status != OrderStatus.PENDING_PROCESSING) {
            return false;
        }
        status = OrderStatus.APPROVED;
        return true;
    }

    /** Applies a payment-failed SAGA event; no-op if the order already left PENDING_PROCESSING. */
    public boolean rejectForPayment() {
        if (status != OrderStatus.PENDING_PROCESSING) {
            return false;
        }
        status = OrderStatus.CANCELED_PAYMENT_REJECTED;
        return true;
    }

    public UUID id() {
        return id;
    }

    public String tenantId() {
        return tenantId;
    }

    public String customerId() {
        return customerId;
    }

    public List<OrderItem> items() {
        return items;
    }

    public DeliveryAddress deliveryAddress() {
        return deliveryAddress;
    }

    public BigDecimal totalAmount() {
        return totalAmount;
    }

    public OrderStatus status() {
        return status;
    }

    public Instant createdAt() {
        return createdAt;
    }
}
