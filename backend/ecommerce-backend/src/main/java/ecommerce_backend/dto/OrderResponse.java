package ecommerce_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(

    Long id,
    String orderNumber,
    String status,
    BigDecimal subtotal,
    BigDecimal shippingCharge,
    BigDecimal taxAmount,
    BigDecimal totalAmount,
    String deliveryName,
    String deliveryPhone,
    String deliveryAddress,
    LocalDateTime createdAt,
    List<OrderItemResponse> items

) {}

