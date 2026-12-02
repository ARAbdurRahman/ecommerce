package ecommerce_backend.dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    String sku,
    String description,
    BigDecimal price,
    BigDecimal discountPrice,
    Integer stockQuantity,
    String brand,
    String imageUrl,
    Long categoryId,
    String categoryName,
    Boolean active
) {}
