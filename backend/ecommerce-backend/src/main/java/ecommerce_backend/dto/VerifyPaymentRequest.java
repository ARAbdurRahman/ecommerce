
package ecommerce_backend.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyPaymentRequest(

        @NotBlank
        String paymentReference,

        boolean simulateSuccess

) {}
