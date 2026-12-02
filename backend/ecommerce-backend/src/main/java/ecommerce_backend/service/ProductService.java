package ecommerce_backend.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ecommerce_backend.dto.ProductRequest;
import ecommerce_backend.dto.ProductResponse;
import ecommerce_backend.entity.Category;
import ecommerce_backend.entity.Product;
import ecommerce_backend.exception.ResourceNotFoundException;
import ecommerce_backend.repository.CategoryRepository;
import ecommerce_backend.repository.ProductRepository;
import ecommerce_backend.specification.ProductSpecifications;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(
            ProductRepository productRepository,
            CategoryRepository categoryRepository) {

        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(
            p.getId(),
            p.getName(),
            p.getSku(),
            p.getDescription(),
            p.getPrice(),
            p.getDiscountPrice(),
            p.getStockQuantity(),
            p.getBrand(),
            p.getImageUrl(),
            p.getCategory().getId(),
            p.getCategory().getName(),
            p.getActive()
        );
    }

    public ProductResponse uploadProductImage(
            Long id,
            String imageUrl) {

        Product product = getProduct(id);

        product.setImageUrl(imageUrl);

        return toResponse(productRepository.save(product));
    }

    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public ProductResponse getProductById(Long id) {
        return toResponse(getProduct(id));
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Product not found: " + id
                ));
    }

    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new IllegalArgumentException(
                "Product SKU already exists"
            );
        }

        Category category = categoryRepository
            .findById(request.categoryId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Category not found"
                ));

        Product product = new Product();

        applyRequest(product, request, category);

        product.setActive(true);

        return toResponse(productRepository.save(product));
    }

    public ProductResponse updateProduct(
            Long id, ProductRequest request) {

        Product product = getProduct(id);

        if (!product.getSku().equals(request.sku())
                && productRepository.existsBySkuAndIdNot(
                    request.sku(), id)) {

            throw new IllegalArgumentException(
                "Product SKU already exists"
            );
        }

        Category category = categoryRepository
            .findById(request.categoryId())
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Category not found"
                ));

        applyRequest(product, request, category);

        return toResponse(productRepository.save(product));
    }

    private void applyRequest(
            Product product,
            ProductRequest request,
            Category category) {

        if (request.discountPrice() != null &&
                request.discountPrice()
                    .compareTo(request.price()) > 0) {

            throw new IllegalArgumentException(
                "Discount price cannot exceed original price"
            );
        }

        product.setName(request.name());
        product.setSku(request.sku());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setDiscountPrice(request.discountPrice());
        product.setStockQuantity(request.stockQuantity());
        product.setBrand(request.brand());
        product.setImageUrl(request.imageUrl());
        product.setCategory(category);
    }

    public void deleteProduct(Long id) {

        Product product = getProduct(id);

        // Soft delete: preserve order history.
        product.setActive(false);
    }

    public List<ProductResponse> searchProducts(String keyword) {

        return productRepository.findAll(
                ProductSpecifications.filter(
                    keyword, null, null, null
                )
            )
            .stream()
            .map(this::toResponse)
            .toList();
    }

    public Page<ProductResponse> filterProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int page,
            int size,
            String sortBy,
            String direction) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                "Invalid pagination parameters"
            );
        }

        if (minPrice != null && maxPrice != null &&
                minPrice.compareTo(maxPrice) > 0) {

            throw new IllegalArgumentException(
                "Minimum price cannot exceed maximum price"
            );
        }

        List<String> allowedSortFields =
            List.of("name", "price", "createdAt");

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                "Invalid sorting field"
            );
        }

        Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(
            page, size, sort
        );

        Page<Product> products =
            productRepository.findAll(
                ProductSpecifications.filter(
                    keyword, categoryId, minPrice, maxPrice
                ),
                pageable
            );

        return products.map(this::toResponse);
    }
}
