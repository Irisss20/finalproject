package com.example.delivery_service.controller;

import com.example.delivery_service.dto.CourierDto;
import com.example.delivery_service.dto.DeliveryOrderDto;
import com.example.delivery_service.dto.SupportTicketDto;
import com.example.delivery_service.dto.UserDto;
import com.example.delivery_service.entity.User;
import com.example.delivery_service.repository.CourierRepository;
import com.example.delivery_service.repository.DeliveryOrderRepository;
import com.example.delivery_service.repository.SupportTicketRepository;
import com.example.delivery_service.repository.UserRepository;
import com.example.delivery_service.service.CourierService;
import com.example.delivery_service.service.OrderService;
import com.example.delivery_service.service.SupportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    
    private final UserRepository userRepository;
    private final CourierRepository courierRepository;
    private final DeliveryOrderRepository orderRepository;
    private final SupportTicketRepository supportTicketRepository;

    public AdminController(
        UserRepository userRepository,
        CourierRepository courierRepository,
        DeliveryOrderRepository orderRepository,
        SupportTicketRepository supportTicketRepository
    ) {
        this.userRepository = userRepository;
        this.courierRepository = courierRepository;
        this.orderRepository = orderRepository;
        this.supportTicketRepository = supportTicketRepository;
    }

    /**
     * Получить список всех зарегистрированных пользователей
     * Доступ: только ADMIN
     */
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Получить список всех курьеров с координатами
     * Доступ: только ADMIN
     */
    @GetMapping("/couriers")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CourierDto> getAllCouriers() {
        return courierRepository.findAll().stream()
                .map(CourierService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Получить список всех заказов
     * Доступ: только ADMIN
     */
    @GetMapping("/orders")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DeliveryOrderDto> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Получить все тикеты поддержки
     * Доступ: только ADMIN
     */
    @GetMapping("/support/tickets")
    @PreAuthorize("hasRole('ADMIN')")
    public List<SupportTicketDto> getAllSupportTickets() {
        return supportTicketRepository.findAll().stream()
                .map(SupportService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Статистика для админ-панели
     * Доступ: только ADMIN
     */
    @GetMapping("/stats")
    @PreAuthorize("hasRole('ADMIN')")
    public AdminStats getStats() {
        long totalUsers = userRepository.count();
        long totalCouriers = courierRepository.count();
        long totalOrders = orderRepository.count();
        long openTickets = supportTicketRepository.findAll().stream()
                .filter(t -> t.getStatus() == com.example.delivery_service.entity.SupportTicket.Status.OPEN)
                .count();
        
        return new AdminStats(totalUsers, totalCouriers, totalOrders, openTickets);
    }

    // DTO для статистики
    public record AdminStats(
        long totalUsers,
        long totalCouriers,
        long totalOrders,
        long openSupportTickets
    ) {}
}
