package ecommerce_backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ecommerce_backend.dto.AddToCartRequest;
import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.dto.CartResponse;
import ecommerce_backend.dto.UpdateCartItemRequest;
import ecommerce_backend.entity.User;
import ecommerce_backend.service.CartService;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // 1. View cart
    @GetMapping
    public ApiResponse<CartResponse> getCart(
            @AuthenticationPrincipal User user) {

        return ApiResponse.success(
            "Cart retrieved successfully",
            cartService.getCart(user)
        );
    }

    // 2. Add product to cart
    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CartResponse> addToCart(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddToCartRequest request) {

        return ApiResponse.success(
            "Product added to cart",
            cartService.addToCart(user, request)
        );
    }

    // 3. Update product quantity
    @PutMapping("/items/{productId}")
    public ApiResponse<CartResponse> updateQuantity(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return ApiResponse.success(
            "Cart quantity updated",
            cartService.updateQuantity(
                user, productId, request
            )
        );
    }

    // 4. Remove one product
    @DeleteMapping("/items/{productId}")
    public ApiResponse<CartResponse> removeItem(
            @AuthenticationPrincipal User user,
            @PathVariable Long productId) {

        return ApiResponse.success(
            "Product removed from cart",
            cartService.removeItem(user, productId)
        );
    }

    // 5. Clear cart
    @DeleteMapping
    public ApiResponse<Void> clearCart(
            @AuthenticationPrincipal User user) {

        cartService.clearCart(user);

        return ApiResponse.success(
            "Shopping cart cleared",
            null
        );
    }
}
