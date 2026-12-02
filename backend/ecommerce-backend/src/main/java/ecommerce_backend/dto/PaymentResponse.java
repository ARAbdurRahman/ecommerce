
package ecommerce_backend.dto;

import java.math.BigDecimal;

public record PaymentResponse(
        Long paymentId,
        Long orderId,
        String orderNumber,
        String paymentReference,
        String transactionId,
        BigDecimal amount,
        String currency,
        String status
) {}
