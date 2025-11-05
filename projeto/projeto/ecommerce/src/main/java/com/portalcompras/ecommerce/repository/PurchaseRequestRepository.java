package com.portalcompras.ecommerce.repository;

import com.portalcompras.ecommerce.model.PurchaseRequest;
import com.portalcompras.ecommerce.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseRequestRepository extends JpaRepository<PurchaseRequest, Long> {
    
    // Método para o usuário comum ver suas próprias requisições
    List<PurchaseRequest> findByRequestedByUsername(String username);
    
    // Método para o admin ver as requisições pendentes
    List<PurchaseRequest> findByStatus(RequestStatus status);
}