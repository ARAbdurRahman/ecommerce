package ecommerce_backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.dto.OrderResponse;
import ecommerce_backend.dto.PlaceOrderRequest;
import ecommerce_backend.dto.UpdateOrderStatusRequest;
import ecommerce_backend.entity.User;
import ecommerce_backend.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 1. Place order
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<OrderResponse> placeOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody PlaceOrderRequest request) {

        return ApiResponse.success(
            "Order placed successfully",
            orderService.placeOrder(user, request)
        );
    }

    // 2. Get my order history
    @GetMapping("/my")
    public ApiResponse<List<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal User user) {

        return ApiResponse.success(
            "Order history retrieved successfully",
            orderService.getMyOrders(user)
        );
    }

    // 3. Get one of my orders
    @GetMapping("/{orderId}")
    public ApiResponse<OrderResponse> getMyOrder(
            @AuthenticationPrincipal User user,
            @PathVariable Long orderId) {

        return ApiResponse.success(
            "Order retrieved successfully",
            orderService.getMyOrder(user, orderId)
        );
    }

    // 4. Admin: get all orders
    @GetMapping("/admin/all")
    public ApiResponse<List<OrderResponse>> getAllOrders() {

        return ApiResponse.success(
            "All orders retrieved successfully",
            orderService.getAllOrders()
        );
    }

    // 5. Admin: update order status
    @PutMapping("/admin/{orderId}/status")
    public ApiResponse<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return ApiResponse.success(
            "Order status updated successfully",
            orderService.updateOrderStatus(
                orderId,
                request.status()
            )
        );
    }
}
