package com.example.delivery_service.dto;

import com.example.delivery_service.entity.PaymentTransaction;
import java.time.LocalDateTime;

public class PaymentTransactionDto {
    private Long id;
    private Long orderId;
    private Long cardId;
    private double amount;
    private PaymentTransaction.Status status;
    private LocalDateTime createdAt;

    public PaymentTransactionDto() {}

    public PaymentTransactionDto(Long id, Long orderId, Long cardId, double amount, 
                                PaymentTransaction.Status status, LocalDateTime createdAt) {
        this.id = id;
        this.orderId = orderId;
        this.cardId = cardId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public Long getCardId() { return cardId; }
    public void setCardId(Long cardId) { this.cardId = cardId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public PaymentTransaction.Status getStatus() { return status; }
    public void setStatus(PaymentTransaction.Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
