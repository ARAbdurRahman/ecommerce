package ecommerce_backend.dto;


import java.math.BigDecimal;

public record CartItemResponse(

    Long cartItemId,
    Long productId,
    String productName,
    String sku,
    String imageUrl,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal

) {}