package com.portalcompras.ecommerce.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
public class PurchaseRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Detalhes do Produto/Aquisição solicitada
    private String productName;
    private BigDecimal unitPrice;
    private String productLink; // Link para onde o produto pode ser comprado
    private Integer quantity;
    private String reason; // Motivo da aquisição


    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // Uma solicitação deve ter um usuário
    private User requestedBy;

    // Status do Pedido
    @Enumerated(EnumType.STRING) // Armazena o enum como texto no banco
    private RequestStatus status = RequestStatus.PENDING; // Status inicial é PENDENTE

    private LocalDateTime requestedDate = LocalDateTime.now(); // Data da solicitação
    

    private String adminFeedback; 

    // --- CONSTRUTORES ---

    // Construtor sem argumentos (CRÍTICO para o JPA e desserialização JSON)
    public PurchaseRequest() {
    }

    // Construtor com todos os argumentos (útil para testes)
    public PurchaseRequest(Long id, String productName, BigDecimal unitPrice, String productLink, Integer quantity, String reason, User requestedBy, RequestStatus status, LocalDateTime requestedDate, String adminFeedback) {
        this.id = id;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.productLink = productLink;
        this.quantity = quantity;
        this.reason = reason;
        this.requestedBy = requestedBy;
        this.status = status;
        this.requestedDate = requestedDate;
        this.adminFeedback = adminFeedback;
    }

    // --- GETTERS E SETTERS ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public String getProductLink() {
        return productLink;
    }

    public void setProductLink(String productLink) {
        this.productLink = productLink;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestedDate() {
        return requestedDate;
    }

    public void setRequestedDate(LocalDateTime requestedDate) {
        this.requestedDate = requestedDate;
    }

    public String getAdminFeedback() {
        return adminFeedback;
    }

    public void setAdminFeedback(String adminFeedback) {
        this.adminFeedback = adminFeedback;
    }
}