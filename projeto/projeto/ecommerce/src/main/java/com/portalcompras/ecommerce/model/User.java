package com.portalcompras.ecommerce.model;

import jakarta.persistence.*;
import lombok.Data; // <--- PRECISA DESTE IMPORT
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Set;

@Entity
@Table(name = "users")
@Data // <--- PRECISA DESTA ANOTAÇÃO para gerar todos os getters/setters
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String username; 
    private String password; 
    
    // O erro getRoles/suer também pode vir daqui
    @ManyToMany(fetch = FetchType.EAGER) 
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles;


}