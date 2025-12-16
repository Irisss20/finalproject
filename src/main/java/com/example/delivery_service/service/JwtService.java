package com.example.delivery_service.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {
    // Секретный ключ в Base64 формате (512 бит для HS512)
    // Сгенерирован с помощью: Base64.getEncoder().encodeToString(Jwts.SIG.HS512.key().build().getEncoded())
    private static final String SECRET_KEY = "3cfa76ef14937c1c0ea519f8fc057a80fcd04a7420f8e8bcd0a7567c272e007b6c4a5f3d9e6b8c4a0d3f8e2b7c9a6e4f8b3d7a2c6e9b4f7a1d8c5e3b9f6a2d4c7e1b8f5a3d9c6b2e8f4a7d1c5b9e3f7a6d2b8c4e9f1a5d7b3c6e2f8a4d9c1b7e5f3a6d8c2b4e7f9a1d5c3b6e8f2a7d4c9b1e5f6a3d8";
    
    // Время жизни токенов
    private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 минут
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 дней

    /**
     * Генерация Access Token
     */
    public String generateAccessToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "access");
        return createToken(claims, email, ACCESS_TOKEN_VALIDITY);
    }

    /**
     * Генерация Refresh Token
     */
    public String generateRefreshToken(String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        return createToken(claims, email, REFRESH_TOKEN_VALIDITY);
    }

    /**
     * Создание JWT токена
     */
    private String createToken(Map<String, Object> claims, String subject, long validity) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + validity);

        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Получить секретный ключ из Base64 строки
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(SECRET_KEY);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Извлечь email из токена
     */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Извлечь тип токена (access/refresh)
     */
    public String extractTokenType(String token) {
        return extractClaim(token, claims -> claims.get("type", String.class));
    }

    /**
     * Извлечь дату истечения
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Извлечь конкретный claim
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Извлечь все claims
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Проверить истёк ли токен
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Валидация токена
     */
    public Boolean validateToken(String token, String email) {
        final String tokenEmail = extractEmail(token);
        return (tokenEmail.equals(email) && !isTokenExpired(token));
    }

    /**
     * Проверить что это Access Token
     */
    public Boolean isAccessToken(String token) {
        return "access".equals(extractTokenType(token));
    }

    /**
     * Проверить что это Refresh Token
     */
    public Boolean isRefreshToken(String token) {
        return "refresh".equals(extractTokenType(token));
    }
}
