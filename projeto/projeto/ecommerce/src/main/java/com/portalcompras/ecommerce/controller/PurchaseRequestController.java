package com.portalcompras.ecommerce.controller;

import com.portalcompras.ecommerce.model.PurchaseRequest;
import com.portalcompras.ecommerce.model.RequestStatus;
import com.portalcompras.ecommerce.model.User;
import com.portalcompras.ecommerce.repository.PurchaseRequestRepository;
import com.portalcompras.ecommerce.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests") // Prefixo para todas as rotas de aquisição
public class PurchaseRequestController {

    @Autowired
    private PurchaseRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository; // Necessário para encontrar o usuário logado

    // ----------------------------------------------------------------------
    // ENDPOINTS PARA O USUÁRIO (ROLE_USER)
    // ----------------------------------------------------------------------

    /**
     * Rota: POST /api/requests
     * Usuário: Qualquer usuário logado.
     * Função: Cria uma nova solicitação de aquisição, definindo o status como PENDING.
     */
    @PreAuthorize("isAuthenticated()") // Permite USER e ADMIN criarem
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // Retorna status 201
    public PurchaseRequest createRequest(@RequestBody PurchaseRequest request) {
        // 1. Obtém o nome de usuário (username) do contexto de segurança
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();

        // 2. Busca a entidade User no banco de dados para a associação
        User currentUser = userRepository.findByUsername(currentUsername)
            .orElseThrow(() -> new RuntimeException("Usuário logado não encontrado no banco!"));

        // 3. Associa a solicitação ao usuário logado e define o status inicial
        request.setRequestedBy(currentUser);
        request.setStatus(RequestStatus.PENDING);
        
        return requestRepository.save(request);
    }

    /**
     * Rota: GET /api/requests/my
     * Usuário: ROLE_USER
     * Função: Lista APENAS as solicitações criadas pelo usuário logado.
     */
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/my")
    public List<PurchaseRequest> getMyRequests() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUsername = auth.getName();
        
        // Usa o método personalizado do Repository (findByRequestedByUsername)
        return requestRepository.findByRequestedByUsername(currentUsername);
    }
    
    // ----------------------------------------------------------------------
    // ENDPOINTS PARA O ADMINISTRADOR (ROLE_ADMIN)
    // ----------------------------------------------------------------------

    /**
     * Rota: GET /api/requests/pending
     * Usuário: ROLE_ADMIN
     * Função: Lista todas as solicitações com status PENDENTE (para análise).
     */
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/pending")
    public List<PurchaseRequest> getPendingRequests() {
        // Usa o método personalizado do Repository (findByStatus)
        return requestRepository.findByStatus(RequestStatus.PENDING);
    }
    
    /**
     * Rota: PUT /api/requests/{id}/approve
     * Usuário: ROLE_ADMIN
     * Função: Aprova uma solicitação de aquisição.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/approve")
    public ResponseEntity<PurchaseRequest> approveRequest(@PathVariable Long id) {
        return requestRepository.findById(id)
            .map(request -> {
                request.setStatus(RequestStatus.APPROVED);
                // Opcional: Limpa o feedback do admin se for aprovado
                request.setAdminFeedback(null); 
                return ResponseEntity.ok(requestRepository.save(request));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * Classe auxiliar para receber o feedback (motivo da negação).
     * Nota: Essa classe interna precisa de Getters/Setters para o Spring mapear o JSON.
     */
    private static class AdminFeedback {
        private String feedback;

        public String getFeedback() {
            return feedback;
        }

        public void setFeedback(String feedback) {
            this.feedback = feedback;
        }
    }

    /**
     * Rota: PUT /api/requests/{id}/deny
     * Usuário: ROLE_ADMIN
     * Função: Nega uma solicitação de aquisição, permitindo um feedback.
     */
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/deny")
    public ResponseEntity<PurchaseRequest> denyRequest(@PathVariable Long id, 
                                                       @RequestBody(required = false) AdminFeedback adminFeedback) {
        return requestRepository.findById(id)
            .map(request -> {
                request.setStatus(RequestStatus.DENIED);
                
                // Salva o feedback do administrador, se fornecido
                if (adminFeedback != null && adminFeedback.getFeedback() != null && !adminFeedback.getFeedback().isEmpty()) {
                    request.setAdminFeedback(adminFeedback.getFeedback());
                } else {
                    request.setAdminFeedback("Negado pelo Administrador."); // Feedback padrão
                }
                
                return ResponseEntity.ok(requestRepository.save(request));
            })
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}