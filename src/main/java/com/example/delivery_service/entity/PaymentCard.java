package com.example.delivery_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_cards")
@Data
@NoArgsConstructor
public class PaymentCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    // Маскированный номер карты (например: **** **** **** 1234)
    @Column(nullable = false)
    private String maskedCardNumber;

    // Имя держателя карты
    @Column(nullable = false)
    private String cardholderName;

    // Дата создания
    @Column(nullable = false)
    private LocalDateTime createdAt;

    // Это основная карта?
    @Column(nullable = false)
    private boolean isDefault;
}
