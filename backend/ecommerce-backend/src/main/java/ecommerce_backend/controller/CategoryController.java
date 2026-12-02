package ecommerce_backend.controller;



import org.springframework.web.bind.annotation.*;

import ecommerce_backend.dto.ApiResponse;
import ecommerce_backend.dto.CategoryRequest;
import ecommerce_backend.entity.Category;
import ecommerce_backend.repository.CategoryRepository;
import ecommerce_backend.service.CategoryService;

import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@CrossOrigin(origins = "http://localhost:5173")
public class CategoryController {

    private final CategoryService service;

    public CategoryController(CategoryService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<List<Category>> getAll() {
        return ApiResponse.success(
            "Categories retrieved successfully",
            service.getAllCategories()
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<Category> getById(
            @PathVariable Long id) {

        return ApiResponse.success(
            "Category retrieved successfully",
            service.getCategory(id)
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Category> create(
            @Valid @RequestBody CategoryRequest request) {

        return ApiResponse.success(
            "Category created successfully",
            service.createCategory(request)
        );
    }

    @PutMapping("/{id}")
    public ApiResponse<Category> update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        return ApiResponse.success(
            "Category updated successfully",
            service.updateCategory(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            @PathVariable Long id) {

        service.deleteCategory(id);

        return ApiResponse.success(
            "Category deactivated successfully",
            null
        );
    }
}
