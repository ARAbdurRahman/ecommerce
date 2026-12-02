package ecommerce_backend.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ecommerce_backend.dto.OrderItemResponse;
import ecommerce_backend.dto.OrderResponse;
import ecommerce_backend.dto.PlaceOrderRequest;
import ecommerce_backend.entity.Address;
import ecommerce_backend.entity.Cart;
import ecommerce_backend.entity.CartItem;
import ecommerce_backend.entity.Order;
import ecommerce_backend.entity.OrderItem;
import ecommerce_backend.entity.Product;
import ecommerce_backend.entity.User;
import ecommerce_backend.exception.ResourceNotFoundException;
import ecommerce_backend.repository.AddressRepository;
import ecommerce_backend.repository.CartRepository;
import ecommerce_backend.repository.OrderRepository;
import ecommerce_backend.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            CartRepository cartRepository,
            ProductRepository productRepository) {

        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    private static final BigDecimal SHIPPING_CHARGE =
        BigDecimal.ZERO;

    private static final BigDecimal TAX_AMOUNT =
        BigDecimal.ZERO;

    // Place order
    public OrderResponse placeOrder(
            User user,
            PlaceOrderRequest request) {

        Address address = addressRepository
            .findByIdAndUser_Id(
                request.addressId(),
                user.getId()
            )
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Delivery address not found"
                ));

        Cart cart = cartRepository
            .findFirstByUser_IdAndStatus(
                user.getId(), "ACTIVE"
            )
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Shopping cart is empty"
                ));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                "Shopping cart is empty"
            );
        }

        // Lock product rows in sorted ID order.
        // This reduces the chance of checkout deadlocks.
        List<CartItem> cartItems =
            new ArrayList<>(cart.getItems());

        cartItems.sort(
            (a, b) -> a.getProduct().getId()
                .compareTo(b.getProduct().getId())
        );

        Order order = new Order();

        order.setUser(user);
        order.setAddress(address);
        order.setOrderNumber(
            "ORD-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 16)
                .toUpperCase()
        );
        order.setStatus("PENDING");

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Long productId = cartItem.getProduct().getId();

            Product product = productRepository
                .findByIdForUpdate(productId)
                .orElseThrow(() ->
                    new ResourceNotFoundException(
                        "Product not found: " + productId
                    ));

            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new IllegalArgumentException(
                    product.getName() + " is unavailable"
                );
            }

            int quantity = cartItem.getQuantity();

            if (quantity <= 0 ||
                    product.getStockQuantity() < quantity) {

                throw new IllegalArgumentException(
                    "Insufficient stock for " + product.getName()
                );
            }

            BigDecimal unitPrice = getSellingPrice(product);

            BigDecimal lineTotal = unitPrice.multiply(
                BigDecimal.valueOf(quantity)
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setSku(product.getSku());
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);
            orderItem.setLineTotal(lineTotal);

            order.addItem(orderItem);

            subtotal = subtotal.add(lineTotal);

            // Reduce stock inside the same transaction
            product.setStockQuantity(
                product.getStockQuantity() - quantity
            );

            productRepository.save(product);
        }

        BigDecimal totalAmount = subtotal
            .add(SHIPPING_CHARGE)
            .add(TAX_AMOUNT);

        order.setSubtotal(subtotal);
        order.setShippingCharge(SHIPPING_CHARGE);
        order.setTaxAmount(TAX_AMOUNT);
        order.setTotalAmount(totalAmount);

        Order savedOrder = orderRepository.save(order);

        // Clear cart only after the order has been saved.
        cart.getItems().clear();
        cartRepository.save(cart);

        return toResponse(savedOrder);
    }

    private BigDecimal getSellingPrice(Product product) {

        if (product.getDiscountPrice() != null &&
                product.getDiscountPrice()
                    .compareTo(BigDecimal.ZERO) > 0) {

            return product.getDiscountPrice();
        }

        return product.getPrice();
    }

    // Get logged-in customer's order history
    @Transactional(readOnly = true)
    public List<OrderResponse> getMyOrders(User user) {

        return orderRepository
            .findAllByUser_IdOrderByCreatedAtDesc(user.getId())
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // Get one order belonging to the customer
    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(
            User user,
            Long orderId) {

        Order order = orderRepository
            .findByIdAndUser_Id(orderId, user.getId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Order not found"
                ));

        return toResponse(order);
    }

    // Admin: view all orders
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }
    private boolean isValidTransition(
            String current,
            String next) {

        return switch (current) {
            case "PENDING" ->
                next.equals("CONFIRMED");

            case "CONFIRMED" ->
                next.equals("PROCESSING");

            case "PROCESSING" ->
                next.equals("SHIPPED");

            case "SHIPPED" ->
                next.equals("DELIVERED");

            default -> false;
        };
    }


    // Admin: update order status
    public OrderResponse updateOrderStatus(
            Long orderId,
            String newStatus) {

        String status = newStatus.trim().toUpperCase();

        List<String> allowedStatuses = List.of(
            "PENDING",
            "CONFIRMED",
            "PROCESSING",
            "SHIPPED",
            "DELIVERED",
            "CANCELLED"
        );

        if (!allowedStatuses.contains(status)) {
            throw new IllegalArgumentException(
                "Invalid order status"
            );
        }

        Order order = orderRepository
            .findByIdForUpdate(orderId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Order not found"
                ));
        

        String currentStatus = order.getStatus();
        if (!isValidTransition(currentStatus, status)) {
            throw new IllegalArgumentException(
                "Invalid order status transition: "
                + currentStatus + " -> " + status
            );
        }


        if (currentStatus.equals("CANCELLED") ||
                currentStatus.equals("DELIVERED")) {
            throw new IllegalArgumentException(
                "This order can no longer be updated"
            );
        }

        if (status.equals("CANCELLED")) {
            throw new IllegalArgumentException(
                "Use the customer cancellation workflow or "
                + "implement inventory restoration before "
                + "admin cancellation"
            );
        }

        order.setStatus(status);

        return toResponse(order);
    }

    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items =
            order.getItems().stream()
                .map(item -> new OrderItemResponse(
                    item.getProduct().getId(),
                    item.getProductName(),
                    item.getSku(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getLineTotal()
                ))
                .toList();

        Address address = order.getAddress();

        String deliveryAddress =
            address.getAddressLine1()
            + (address.getAddressLine2() == null
                ? ""
                : ", " + address.getAddressLine2())
            + ", " + address.getCity()
            + ", " + (address.getState() == null
                ? ""
                : address.getState())
            + " - " + address.getPostalCode()
            + ", " + address.getCountry();

        return new OrderResponse(
            order.getId(),
            order.getOrderNumber(),
            order.getStatus(),
            order.getSubtotal(),
            order.getShippingCharge(),
            order.getTaxAmount(),
            order.getTotalAmount(),
            address.getFullName(),
            address.getPhone(),
            deliveryAddress,
            order.getCreatedAt(),
            items
        );
    }
}
