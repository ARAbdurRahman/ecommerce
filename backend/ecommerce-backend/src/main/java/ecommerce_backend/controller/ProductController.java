package ecommerce_backend.controller;


import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;


import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.dto.ProductRequest;
import ecommerce_backend.dto.ProductResponse;
import ecommerce_backend.entity.Product;
import ecommerce_backend.service.FileStorageService;
import ecommerce_backend.service.ProductService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "http://localhost:5173")
public class ProductController {

    private final ProductService service;
    private final FileStorageService fileStorageService;

    public ProductController(
            ProductService service,
            FileStorageService fileStorageService) {

        this.service = service;
        this.fileStorageService = fileStorageService;
    }


    @GetMapping
    public ApiResponse<List<ProductResponse>> getAll() {
        return ApiResponse.success(
            "Products retrieved successfully",
            service.getAllProducts()
        );
    }
    @PostMapping(
    	    value = "/{id}/image",
    	    consumes = "multipart/form-data"
    	)
    	public ApiResponse<ProductResponse> uploadImage(
    	        @PathVariable Long id,
    	        @RequestParam("file") MultipartFile file)
    	        throws IOException {

    	    String imageUrl = fileStorageService.upload(file);

    	    return ApiResponse.success(
    	        "Product image uploaded successfully",
    	        service.uploadProductImage(id, imageUrl)
    	    );
    	}


    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getById(
            @PathVariable Long id) {

        return ApiResponse.success(
            "Product retrieved successfully",
            service.getProductById(id)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> create(
            @Valid @RequestBody ProductRequest request) {

        return ApiResponse.success(
            "Product created successfully",
            service.createProduct(request)
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        return ApiResponse.success(
            "Product updated successfully",
            service.updateProduct(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id) {

        service.deleteProduct(id);

        return ApiResponse.success(
            "Product deactivated successfully",
            null
        );
    }

    @GetMapping("/search")
    public ApiResponse<List<ProductResponse>> search(
            @RequestParam String keyword) {

        return ApiResponse.success(
            "Search completed",
            service.searchProducts(keyword)
        );
    }

    @GetMapping("/filter")
    public ApiResponse<Page<ProductResponse>> filter(

            @RequestParam(required = false)
            String keyword,

            @RequestParam(required = false)
            Long categoryId,

            @RequestParam(required = false)
            BigDecimal minPrice,

            @RequestParam(required = false)
            BigDecimal maxPrice,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String direction) {

        return ApiResponse.success(
            "Products filtered successfully",
            service.filterProducts(
                keyword,
                categoryId,
                minPrice,
                maxPrice,
                page,
                size,
                sortBy,
                direction
            )
        );
    }
}
