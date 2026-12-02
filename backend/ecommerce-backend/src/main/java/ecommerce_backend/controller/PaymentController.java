
package ecommerce_backend.controller;

import ecommerce_backend.dto.*;
import ecommerce_backend.entity.User;
import ecommerce_backend.service.PaymentService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Create Mock Payment
    @PostMapping("/create")
    public ApiResponse<CreatePaymentResponse> createPayment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreatePaymentRequest request) {

        return ApiResponse.success(
                "Mock payment created successfully",
                paymentService.createPayment(user, request)
        );
    }

    // Verify Mock Payment
    @PostMapping("/verify")
    public ApiResponse<PaymentResponse> verifyPayment(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody VerifyPaymentRequest request) {

        return ApiResponse.success(
                "Mock payment verification completed",
                paymentService.verifyPayment(user, request)
        );
    }
}
