package ecommerce_backend.dto;

import jakarta.validation.constraints.NotNull;

public record PlaceOrderRequest(

    @NotNull
    Long addressId

) {}
