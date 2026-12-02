package ecommerce_backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;


import ecommerce_backend.entity.Role;

public interface RoleRepository
extends JpaRepository<Role, Long> {

Optional<Role> findByName(String name);
}

