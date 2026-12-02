
package ecommerce_backend.dto;

import java.math.BigDecimal;

public record CreatePaymentResponse(
        String paymentReference,
        BigDecimal amount,
        String currency,
        String internalOrderNumber,
        String status
) {}
