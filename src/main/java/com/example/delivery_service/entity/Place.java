package com.example.delivery_service.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "places")
@Data
@NoArgsConstructor
public class Place {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlaceType type;

    @Column(nullable = false)
    private String city;
    
    @Column(nullable = false)
    private String street;
    
    @Column(nullable = false)
    private String house;

    // НОВОЕ: координаты места для карты (точка A)
    @Column
    private Double latitude;

    @Column
    private Double longitude;

    public enum PlaceType { SHOP, RESTAURANT }
}
