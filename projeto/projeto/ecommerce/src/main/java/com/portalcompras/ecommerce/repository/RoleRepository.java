package com.portalcompras.ecommerce.repository; // DEVE SER EXATAMENTE ISSO

import com.portalcompras.ecommerce.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; 

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}