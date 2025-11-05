package com.portalcompras.ecommerce.repository;

import com.portalcompras.ecommerce.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // Certifique-se de que este import existe!

public interface UserRepository extends JpaRepository<User, Long> {

    // ESTA LINHA ESTAVA FALTANDO OU ESTAVA INCORRETA:
    Optional<User> findByUsername(String username); // <-- Adicione/Verifique esta linha

}