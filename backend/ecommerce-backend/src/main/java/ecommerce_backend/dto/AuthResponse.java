package ecommerce_backend.dto;

import java.util.List;

public record AuthResponse(

    String accessToken,

    String tokenType,

    long expiresIn,

    Long userId,

    String email,

    String firstName,

    List<String> roles

) {}
