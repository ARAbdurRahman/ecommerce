package ecommerce_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import ecommerce_backend.entity.Address;

import java.util.List;
import java.util.Optional;

public interface AddressRepository
        extends JpaRepository<Address, Long> {

    List<Address> findAllByUser_Id(Long userId);

    Optional<Address> findByIdAndUser_Id(
        Long addressId,
        Long userId
    );
}
