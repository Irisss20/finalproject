package com.example.delivery_service.config;

import com.example.delivery_service.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT фильтр для проверки токенов в каждом запросе
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        
        // Извлекаем заголовок Authorization
        final String authHeader = request.getHeader("Authorization");
        
        // Если заголовка нет или он не начинается с "Bearer ", пропускаем
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Извлекаем токен 
            final String jwt = authHeader.substring(7);
            
            // Извлекаем email из токена
            final String userEmail = jwtService.extractEmail(jwt);

            // Если email есть и пользователь ещё не аутентифицирован
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Загружаем пользователя из БД
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(userEmail);

                // Проверяем что это Access Token и он валидный
                if (jwtService.isAccessToken(jwt) && jwtService.validateToken(jwt, userDetails.getUsername())) {
                    
                    // Создаём объект аутентификации
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // Устанавливаем аутентификацию в контекст Spring Security
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Если токен невалидный
            logger.error("JWT validation error: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
