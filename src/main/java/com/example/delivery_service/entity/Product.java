package com.example.delivery_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Название товара не может быть пустым")
    private String name;

    @Column
    private String description;

    @Column(nullable = false)
    @Positive(message = "Цена должна быть больше 0")
    private double price;

    @Column(nullable = false)
    @Positive(message = "Вес должен быть больше 0")
    private double weightKg;

    @ManyToOne
    @JoinColumn(name = "place_id")
    private Place place;
}
