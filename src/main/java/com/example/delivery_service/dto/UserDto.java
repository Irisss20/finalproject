package com.example.delivery_service.dto;

import com.example.delivery_service.entity.User;

public record UserDto(
        Long id,
        String email,
        String name,
        String role
) {
    public static UserDto fromEntity(User user) {
        return new UserDto(
            user.getId(),
            user.getEmail(),
            user.getName(),
            user.getRole().toString()
        );
    }
}
