package com.example.delivery_service.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
public class User {
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    @Email(message = "Email должен быть валидным")
    private String email;

    @Column(nullable = false)
    @NotBlank(message = "Имя не может быть пустым")
    private String name;

    @Column(nullable = false)
    @NotBlank(message = "Пароль не может быть пустым")
    private String password; // Храним BCrypt хеш

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    // ОБНОВЛЕНО: добавлена роль COURIER
    public enum Role { USER, ADMIN, COURIER }
}
