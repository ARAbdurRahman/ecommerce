package ecommerce_backend.specification;

import java.math.BigDecimal;
import org.springframework.data.jpa.domain.Specification;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import ecommerce_backend.entity.Product;

public class ProductSpecifications {

	public static Specification<Product> filter(
	        String keyword,
	        Long categoryId,
	        BigDecimal minPrice,
	        BigDecimal maxPrice) {

	    return (root, query, cb) -> {
	        List<Predicate> predicates = new ArrayList<>();

	        if (keyword != null && !keyword.isBlank()) {
	            predicates.add(cb.like(
	                    cb.lower(root.get("name")),
	                    "%" + keyword.toLowerCase() + "%"
	            ));
	        }

	        if (categoryId != null) {
	            predicates.add(cb.equal(
	                    root.get("category").get("id"), categoryId
	            ));
	        }

	        if (minPrice != null) {
	            predicates.add(cb.greaterThanOrEqualTo(
	                    root.get("price"), minPrice
	            ));
	        }

	        if (maxPrice != null) {
	            predicates.add(cb.lessThanOrEqualTo(
	                    root.get("price"), maxPrice
	            ));
	        }

	        return cb.and(predicates.toArray(new Predicate[0]));
	    };
	}
    
}

