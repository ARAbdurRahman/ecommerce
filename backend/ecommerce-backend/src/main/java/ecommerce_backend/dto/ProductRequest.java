package ecommerce_backend.dto;




import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;

public record ProductRequest(

    @NotBlank
    String name,

    @NotBlank
    String sku,

    String description,

    @NotNull
    @DecimalMin("0.00")
    BigDecimal price,

    @DecimalMin("0.00")
    BigDecimal discountPrice,

    @NotNull
    @Min(0)
    Integer stockQuantity,

    String brand,

    String imageUrl,

    @NotNull
    Long categoryId

) {}
