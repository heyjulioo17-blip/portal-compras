package com.portalcompras.ecommerce.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.access.prepost.PreAuthorize; // Import necessário

@Controller 
public class WebController {

    // 1. Rota raiz: Redireciona para a solicitação (ou login).
    @GetMapping("/")
    public String redirectToSolicitacao() {
        return "redirect:/solicitacao"; 
    }

    // 2. Rota do Formulário: Carrega o template solicitacao.html
    // Nota: Requer autenticação, mas não role específico.
    @GetMapping("/solicitacao")
    public String showSolicitacaoForm() {
        return "solicitacao"; 
    }
    
    // 3. Rota de Administração: Carrega o template admin.html (ADICIONADO)
    /**
     * Rota para a tela de administração/pendências.
     * Protegida por @PreAuthorize para garantir que apenas o ADMIN acesse.
     */
    @PreAuthorize("hasRole('ADMIN')") 
    @GetMapping("/admin")
    public String showAdminDashboard() {
        return "admin"; // Carrega o template src/main/resources/templates/admin.html
    }
}