package com.example.delivery_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "delivery_orders")
@Data
@NoArgsConstructor
public class DeliveryOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items;

    @Column(nullable = false)
    private double totalWeightKg;  // Общий вес заказа

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    @Column(nullable = false)
    private String address;

    @Column
    private Integer estimatedMinutes;

    @ManyToOne
    @JoinColumn(name = "courier_id")
    private Courier courier;

    public enum Status {
        CREATED, ASSIGNED, IN_DELIVERY, DELIVERED, CANCELED
    }
}
