package ecommerce_backend.repository;
import org.springframework.data.jpa.repository.JpaRepository;

import ecommerce_backend.entity.Cart;

import java.util.Optional;

public interface CartRepository
        extends JpaRepository<Cart, Long> {

    Optional<Cart> findFirstByUser_IdAndStatus(
        Long userId,
        String status
    );
}
