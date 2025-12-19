package com.example.delivery_service.dto;

import java.time.LocalDateTime;

public class PaymentCardDto {
    private Long id;
    private Long userId;
    private String maskedCardNumber;
    private String cardholderName;
    private LocalDateTime createdAt;
    private boolean isDefault;

    public PaymentCardDto() {}

    public PaymentCardDto(Long id, Long userId, String maskedCardNumber, 
                         String cardholderName, LocalDateTime createdAt, boolean isDefault) {
        this.id = id;
        this.userId = userId;
        this.maskedCardNumber = maskedCardNumber;
        this.cardholderName = cardholderName;
        this.createdAt = createdAt;
        this.isDefault = isDefault;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMaskedCardNumber() { return maskedCardNumber; }
    public void setMaskedCardNumber(String maskedCardNumber) { this.maskedCardNumber = maskedCardNumber; }
    public String getCardholderName() { return cardholderName; }
    public void setCardholderName(String cardholderName) { this.cardholderName = cardholderName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
}
