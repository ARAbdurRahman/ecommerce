package ecommerce_backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import ecommerce_backend.entity.CartItem;

import java.util.Optional;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCart_IdAndProduct_Id(
        Long cartId,
        Long productId
    );
}

