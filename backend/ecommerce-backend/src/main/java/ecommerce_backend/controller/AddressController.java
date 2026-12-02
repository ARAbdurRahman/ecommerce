package ecommerce_backend.controller;


import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import ecommerce_backend.dto.AddressRequest;
import ecommerce_backend.dto.AddressResponse;
import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.entity.User;
import ecommerce_backend.service.AddressService;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AddressResponse> create(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody AddressRequest request) {

        return ApiResponse.success(
            "Address created successfully",
            addressService.create(user, request)
        );
    }

    @GetMapping
    public ApiResponse<List<AddressResponse>> getMyAddresses(
            @AuthenticationPrincipal User user) {

        return ApiResponse.success(
            "Addresses retrieved successfully",
            addressService.getMyAddresses(user)
        );
    }
}

