package com.portalcompras.ecommerce.config;

import com.portalcompras.ecommerce.model.Role;
import com.portalcompras.ecommerce.model.User;
import com.portalcompras.ecommerce.repository.RoleRepository;
import com.portalcompras.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Este método é executado assim que a aplicação Spring Boot é iniciada
    @Override
    public void run(String... args) throws Exception {
        
        // NOTA IMPORTANTE:
        // Se você continuar tendo erros de credencial, certifique-se que no seu 
        // application.properties/yml você tem:
        // spring.jpa.hibernate.ddl-auto=create-drop (para testes)
        // Isso garante que os usuários antigos sejam removidos e os novos, 
        // com senhas codificadas, sejam criados a cada reinício.
        
        // 1. Cria os papéis (Roles) se não existirem
        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
            .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_ADMIN")));
            
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseGet(() -> roleRepository.save(new Role(null, "ROLE_USER")));

        // 2. Cria o ADMIN padrão (se não existir)
        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            // A senha deve ser CODIFICADA!
            admin.setPassword(passwordEncoder.encode("senha123")); 
            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            admin.setRoles(adminRoles);
            userRepository.save(admin);
            System.out.println("--- ADMIN criado: 'admin' / 'senha123' ---");
        }

        // 3. Cria um USUÁRIO padrão (se não existir)
        if (userRepository.findByUsername("user").isEmpty()) {
            User standardUser = new User();
            standardUser.setUsername("user");
            // A senha pura será 'usuario123' (melhor para teste que '123')
            standardUser.setPassword(passwordEncoder.encode("usuario123")); 
            Set<Role> userRoles = new HashSet<>();
            userRoles.add(userRole);
            standardUser.setRoles(userRoles);
            userRepository.save(standardUser);
            System.out.println("--- USUÁRIO criado: 'user' / 'usuario123' ---");
        }
    }
}