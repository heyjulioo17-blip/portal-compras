package com.portalcompras.ecommerce.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthCheckController {

    // 🛑 ESTE MÉTODO DEVE ESTAR COMENTADO OU REMOVIDO!
    // Ele causa conflito com o WebController.
    /*
    @GetMapping("/")
    public String welcome() {
        return "Login bem-sucedido! Bem-vindo ao Portal de Compras!";
    }
    */ 

    @GetMapping("/api/status")
    public String status() {
        return "Status: OK";
    }
}