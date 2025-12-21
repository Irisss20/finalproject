package com.example.delivery_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "couriers")
@Data
@NoArgsConstructor
public class Courier {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportType transportType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;

    // НОВОЕ: координаты курьера для отображения на карте
    @Column
    private Double latitude;

    @Column
    private Double longitude;

    public enum TransportType { FOOT, BIKE, CAR }
    public enum Status { AVAILABLE, BUSY, OFFLINE }
}
