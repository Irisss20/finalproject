package com.example.delivery_service.controller;

import com.example.delivery_service.dto.UserDto;
import com.example.delivery_service.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Request DTO для регистрации
    public record RegisterRequest(
            @NotBlank(message = "Email не может быть пустым")
            @Email(message = "Email должен быть валидным") String email,
            @NotBlank(message = "Имя не может быть пустым") String name,
            @NotBlank(message = "Пароль не может быть пустым") String password
    ) {}

    // Request DTO для логина
    public record LoginRequest(
            @NotBlank(message = "Email не может быть пустым") String email,
            @NotBlank(message = "Пароль не может быть пустым") String password
    ) {}

    // Request DTO для обновления токена
    public record RefreshTokenRequest(
            @NotBlank(message = "Refresh token не может быть пустым") String refreshToken
    ) {}

    /**
     * Регистрация нового пользователя
     * Возвращает: user, accessToken, refreshToken
     */
    @PostMapping("/register")
    public UserService.AuthResponse register(@RequestBody @Valid RegisterRequest request) {
        return userService.register(request.email(), request.name(), request.password());
    }

    /**
     * Логин (аутентификация)
     * Возвращает: user, accessToken, refreshToken
     */
    @PostMapping("/login")
    public UserService.AuthResponse login(@RequestBody @Valid LoginRequest request) {
        return userService.authenticate(request.email(), request.password());
    }

    /**
     * Обновление Access Token с помощью Refresh Token
     * Возвращает: новый accessToken
     */
    @PostMapping("/refresh")
    public UserService.TokenRefreshResponse refreshToken(@RequestBody @Valid RefreshTokenRequest request) {
        return userService.refreshToken(request.refreshToken());
    }

    /**
     * Получить информацию о текущем авторизованном пользователе
     * Требует Access Token в заголовке Authorization
     */
    @GetMapping("/me")
    public UserDto getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userService.getUserByEmail(email);
    }

    /**
     * Получить пользователя по ID
     * Требует Access Token в заголовке Authorization
     */
    @GetMapping("/{id}")
    public UserDto getUser(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}
