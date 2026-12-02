package ecommerce_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ecommerce_backend.dto.AddToCartRequest;
import ecommerce_backend.dto.CartItemResponse;
import ecommerce_backend.dto.CartResponse;
import ecommerce_backend.dto.UpdateCartItemRequest;
import ecommerce_backend.entity.Cart;
import ecommerce_backend.entity.CartItem;
import ecommerce_backend.entity.Product;
import ecommerce_backend.entity.User;
import ecommerce_backend.exception.ResourceNotFoundException;
import ecommerce_backend.repository.CartItemRepository;
import ecommerce_backend.repository.CartRepository;
import ecommerce_backend.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
    }
    

    // Get active cart or create a new one
    private Cart getOrCreateCart(User user) {

        return cartRepository
            .findFirstByUser_IdAndStatus(
                user.getId(), "ACTIVE"
            )
            .orElseGet(() -> {

                Cart cart = new Cart();
                cart.setUser(user);
                cart.setStatus("ACTIVE");

                return cartRepository.save(cart);
            });
    }

    // Get existing cart without creating a new one
    private Cart findActiveCart(User user) {

        return cartRepository
            .findFirstByUser_IdAndStatus(
                user.getId(), "ACTIVE"
            )
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Shopping cart not found"
                ));
    }

    // Calculate effective selling price
    private BigDecimal getSellingPrice(Product product) {

        if (product.getDiscountPrice() != null &&
                product.getDiscountPrice().compareTo(
                    BigDecimal.ZERO
                ) > 0) {

            return product.getDiscountPrice();
        }

        return product.getPrice();
    }

    // Validate product
    private Product getValidProduct(Long productId) {

        Product product = productRepository
            .findById(productId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Product not found: " + productId
                ));

        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException(
                "Product is not available"
            );
        }

        return product;
    }

    // Add product to cart
    public CartResponse addToCart(
            User user,
            AddToCartRequest request) {

        Product product =
            getValidProduct(request.productId());

        Cart cart = getOrCreateCart(user);

        CartItem item = cartItemRepository
            .findByCart_IdAndProduct_Id(
                cart.getId(),
                product.getId()
            )
            .orElse(null);

        int existingQuantity =
            item == null ? 0 : item.getQuantity();

        int newQuantity =
            existingQuantity + request.quantity();

        if (newQuantity > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Requested quantity exceeds available stock"
            );
        }

        if (item == null) {

            item = new CartItem();

            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(newQuantity);
            item.setUnitPrice(getSellingPrice(product));

        } else {

            item.setQuantity(newQuantity);

            // Refresh the price snapshot when quantity changes
            item.setUnitPrice(getSellingPrice(product));
        }

        cartItemRepository.save(item);

        return toCartResponse(cart);
    }

    // View cart
    @Transactional(readOnly = true)
    public CartResponse getCart(User user) {

        Cart cart = getOrCreateCart(user);

        return toCartResponse(cart);
    }


    // Update item quantity
    public CartResponse updateQuantity(
            User user,
            Long productId,
            UpdateCartItemRequest request) {

        Cart cart = findActiveCart(user);

        CartItem item = cartItemRepository
            .findByCart_IdAndProduct_Id(
                cart.getId(),
                productId
            )
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Product not found in cart"
                ));

        Product product = getValidProduct(productId);

        if (request.quantity() > product.getStockQuantity()) {
            throw new IllegalArgumentException(
                "Requested quantity exceeds available stock"
            );
        }

        item.setQuantity(request.quantity());
        item.setUnitPrice(getSellingPrice(product));

        cartItemRepository.save(item);

        return toCartResponse(cart);
    }

    // Remove one item
    public CartResponse removeItem(
            User user,
            Long productId) {

        Cart cart = findActiveCart(user);

        CartItem item = cartItemRepository
            .findByCart_IdAndProduct_Id(
                cart.getId(),
                productId
            )
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Product not found in cart"
                ));

        cartItemRepository.delete(item);

        return toCartResponse(cart);
    }

    // Clear all cart items
    public void clearCart(User user) {

        Cart cart = findActiveCart(user);

        cart.getItems().clear();

        cartRepository.save(cart);
    }

    // Convert entity to response DTO
    private CartResponse toCartResponse(Cart cart) {

        List<CartItemResponse> items =
            cart.getItems().stream()
                .map(item -> {

                    Product product = item.getProduct();

                    BigDecimal lineTotal =
                        item.getUnitPrice().multiply(
                            BigDecimal.valueOf(
                                item.getQuantity()
                            )
                        );

                    return new CartItemResponse(
                        item.getId(),
                        product.getId(),
                        product.getName(),
                        product.getSku(),
                        product.getImageUrl(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        lineTotal
                    );
                })
                .toList();

        BigDecimal subtotal = items.stream()
            .map(CartItemResponse::lineTotal)
            .reduce(
                BigDecimal.ZERO,
                BigDecimal::add
            );

        int totalItems = items.stream()
            .mapToInt(CartItemResponse::quantity)
            .sum();

        return new CartResponse(
            cart.getId(),
            cart.getStatus(),
            items,
            totalItems,
            subtotal
        );
    }
}
