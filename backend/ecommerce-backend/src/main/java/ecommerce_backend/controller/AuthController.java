package ecommerce_backend.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.dto.AuthResponse;
import ecommerce_backend.dto.LoginRequest;
import ecommerce_backend.dto.RegisterRequest;
import ecommerce_backend.service.AuthService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // Customer Registration
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ApiResponse.success(
            "Registration successful",
            authService.register(request)
        );
    }

    // User Login
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ApiResponse.success(
            "Login successful",
            authService.login(request)
        );
    }
}
