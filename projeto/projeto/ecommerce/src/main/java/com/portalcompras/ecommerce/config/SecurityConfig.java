package com.portalcompras.ecommerce.config;

import com.portalcompras.ecommerce.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true) 
public class SecurityConfig {
    
    private final UserService userService;

    public SecurityConfig(UserService userService) {
        this.userService = userService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        
        http.csrf(AbstractHttpConfigurer::disable);
        
        // Configuração de autorização
        http.authorizeHttpRequests(authorize -> authorize
                // Libera o H2 Console
                .requestMatchers("/h2-console/**").permitAll() 
                // Libera a rota de status
                .requestMatchers("/api/status").permitAll() 
                // ✅ Adicionado: A página do Admin exige a ROLE_ADMIN
                .requestMatchers("/admin").hasRole("ADMIN")
                // Rota visual para o formulário e a raiz, exigindo autenticação
                .requestMatchers("/", "/solicitacao").authenticated() 
                // Tudo o mais exige autenticação (APIs, etc.)
                .anyRequest().authenticated() 
        );

        // ✅ Configuração do Login de Formulário com redirecionamento baseado em ROLE
        http.formLogin(form -> form
            // Endpoint onde o POST de login é enviado
            .loginProcessingUrl("/login") 
            
            // ⭐️ CORREÇÃO CHAVE: Usamos o successHandler para verificar a ROLE
            .successHandler((HttpServletRequest request, HttpServletResponse response, Authentication authentication) -> {
                // 1. Verifica se o usuário autenticado tem a permissão 'ROLE_ADMIN'
                boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

                // 2. Define a URL de destino
                String targetUrl = isAdmin ? "/admin" : "/solicitacao";
                
                // 3. Redireciona o navegador para a URL correta
                response.sendRedirect(request.getContextPath() + targetUrl);
            })

            // Garante que o /login está acessível a todos
            .permitAll() 
        );

        // Configuração do Logout (OK)
        http.logout(logout -> logout
                .logoutUrl("/logout") 
                .logoutSuccessUrl("/")
                .permitAll()
        );

        // Configuração de HTTP Basic (OK)
        http.httpBasic(withDefaults());

        // Libera Frames (OK)
        http.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin));

        return http.build();
    }

    // Providers e Encoders permanecem inalterados
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        // Garantindo que o UserService seja passado para o provider
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userService); 
        authProvider.setPasswordEncoder(passwordEncoder()); 
        return authProvider;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
