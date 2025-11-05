package com.portalcompras.ecommerce.model;

public enum RequestStatus {
    PENDING,    // Pendente de análise (inicial)
    APPROVED,   // Aprovado pelo administrador
    DENIED      // Negado pelo administrador
}