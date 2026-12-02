package ecommerce_backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import ecommerce_backend.dto.CategoryRequest;
import ecommerce_backend.entity.Category;
import ecommerce_backend.exception.ResourceNotFoundException;
import ecommerce_backend.repository.CategoryRepository;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> getAllCategories() {
        return repository.findAll();
    }

    public Category getCategory(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Category not found: " + id
                ));
    }

    public Category createCategory(CategoryRequest request) {

        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new IllegalArgumentException(
                "Category already exists"
            );
        }

        Category category = new Category();

        category.setName(request.name());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());
        category.setActive(
            request.active() == null ? true : request.active()
        );

        return repository.save(category);
    }

    public Category updateCategory(
            Long id, CategoryRequest request) {

        Category category = getCategory(id);

        if (repository.existsByNameIgnoreCaseAndIdNot(
                request.name(), id)) {
            throw new IllegalArgumentException(
                "Category name already exists"
            );
        }

        category.setName(request.name());
        category.setDescription(request.description());
        category.setImageUrl(request.imageUrl());

        if (request.active() != null) {
            category.setActive(request.active());
        }

        return repository.save(category);
    }

    public void deleteCategory(Long id) {

        Category category = getCategory(id);

        // Soft delete to preserve historical product relationships.
        category.setActive(false);
    }
}

