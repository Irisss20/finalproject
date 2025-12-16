package com.example.delivery_service.service;

import com.example.delivery_service.dto.UserDto;
import com.example.delivery_service.entity.User;
import com.example.delivery_service.exception.ApiException;
import com.example.delivery_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /**
     * Регистрация нового пользователя
     */
    @Transactional
    public AuthResponse register(String email, String name, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new ApiException("Email уже зарегистрирован");
        }
        
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        // Хешируем пароль с помощью BCrypt
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(User.Role.USER);
        
        User saved = userRepository.save(user);
        
        // Генерируем токены
        String accessToken = jwtService.generateAccessToken(saved.getEmail());
        String refreshToken = jwtService.generateRefreshToken(saved.getEmail());
        
        return new AuthResponse(
            UserDto.fromEntity(saved),
            accessToken,
            refreshToken
        );
    }

    /**
     * Аутентификация (логин) пользователя
     */
    public AuthResponse authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Пользователь не найден"));
        
        // Проверяем пароль через BCrypt
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ApiException("Неверный пароль");
        }
        
        // Генерируем токены
        String accessToken = jwtService.generateAccessToken(user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getEmail());
        
        return new AuthResponse(
            UserDto.fromEntity(user),
            accessToken,
            refreshToken
        );
    }

    /**
     * Обновление Access Token с помощью Refresh Token
     */
    public TokenRefreshResponse refreshToken(String refreshToken) {
        try {
            // Проверяем что это действительно Refresh Token
            if (!jwtService.isRefreshToken(refreshToken)) {
                throw new ApiException("Невалидный refresh token");
            }
            
            // Извлекаем email из токена
            String email = jwtService.extractEmail(refreshToken);
            
            // Проверяем что пользователь существует
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new ApiException("Пользователь не найден"));
            
            // Валидируем refresh token
            if (!jwtService.validateToken(refreshToken, user.getEmail())) {
                throw new ApiException("Refresh token истёк");
            }
            
            // Генерируем новый Access Token
            String newAccessToken = jwtService.generateAccessToken(user.getEmail());
            
            return new TokenRefreshResponse(newAccessToken);
            
        } catch (Exception e) {
            throw new ApiException("Ошибка обновления токена: " + e.getMessage());
        }
    }

    /**
     * Получить пользователя по ID
     */
    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ApiException("Пользователь не найден"));
        return UserDto.fromEntity(user);
    }

    /**
     * Получить пользователя по email
     */
    public UserDto getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Пользователь не найден"));
        return UserDto.fromEntity(user);
    }

    // DTO для ответа с токенами
    public record AuthResponse(UserDto user, String accessToken, String refreshToken) {}
    
    // DTO для ответа при обновлении токена
    public record TokenRefreshResponse(String accessToken) {}
}
