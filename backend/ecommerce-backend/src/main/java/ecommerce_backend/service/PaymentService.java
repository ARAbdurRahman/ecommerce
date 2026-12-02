
package ecommerce_backend.service;

import ecommerce_backend.dto.*;
import ecommerce_backend.entity.*;
import ecommerce_backend.repository.*;

import ecommerce_backend.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    // Create Mock Payment
    public CreatePaymentResponse createPayment(
            User user,
            CreatePaymentRequest request) {

        Order appOrder = orderRepository.findByIdAndUser_Id(
                request.orderId(),
                user.getId()
        ).orElseThrow(() ->
                new ResourceNotFoundException("Order not found"));

        if (!"PENDING".equals(appOrder.getStatus())) {
            throw new IllegalArgumentException(
                    "This order is not available for payment");
        }

        // Prevent duplicate active payments
        var previousPayments =
                paymentRepository.findAllByOrder_Id(appOrder.getId());

        boolean hasOpenPayment = previousPayments.stream()
                .anyMatch(p ->
                        "CREATED".equals(p.getStatus())
                        || "AUTHORIZED".equals(p.getStatus()));

        if (hasOpenPayment) {
            throw new IllegalArgumentException(
                    "A payment attempt is already in progress");
        }

        // Generate mock payment reference
        String paymentReference =
                "MOCK-PAY-" + UUID.randomUUID();

        Payment payment = new Payment();

        payment.setOrder(appOrder);
        payment.setPaymentReference(paymentReference);
        payment.setAmount(appOrder.getTotalAmount());
        payment.setCurrency("INR");
        payment.setStatus("CREATED");

        paymentRepository.save(payment);

        return new CreatePaymentResponse(
                paymentReference,
                payment.getAmount(),
                payment.getCurrency(),
                appOrder.getOrderNumber(),
                payment.getStatus()
        );
    }

    // Verify Mock Payment
    public PaymentResponse verifyPayment(
            User user,
            VerifyPaymentRequest request) {

        Payment payment = paymentRepository
                .findByPaymentReference(request.paymentReference())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment attempt not found"));

        Order appOrder = payment.getOrder();

        // Check order ownership
        if (!appOrder.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException(
                    "Payment not found");
        }

        // Prevent changing an already completed payment
        if ("SUCCESS".equals(payment.getStatus())) {
            return toResponse(payment);
        }

        if (!"CREATED".equals(payment.getStatus())) {
            throw new IllegalArgumentException(
                    "Payment has already been processed");
        }

        if (request.simulateSuccess()) {

            // Simulate successful transaction
            String transactionId =
                    "MOCK-TXN-" + UUID.randomUUID();

            payment.setTransactionId(transactionId);
            payment.setStatus("SUCCESS");

            // Confirm order only after successful payment
            appOrder.setStatus("CONFIRMED");

        } else {

            // Simulate failed transaction
            payment.setStatus("FAILED");
        }

        paymentRepository.save(payment);

        return toResponse(payment);
    }

    // Convert Entity to Response DTO
    private PaymentResponse toResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getOrder().getOrderNumber(),
                payment.getPaymentReference(),
                payment.getTransactionId(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus()
        );
    }
}
