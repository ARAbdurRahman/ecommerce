package ecommerce_backend.repository;


import org.springframework.data.jpa.repository.JpaRepository;

import ecommerce_backend.entity.OrderItem;

import java.util.List;

public interface OrderItemRepository
        extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findAllByOrder_Id(Long orderId);
}

