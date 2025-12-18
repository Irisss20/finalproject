package com.example.delivery_service.controller;

import com.example.delivery_service.dto.CourierDto;
import com.example.delivery_service.dto.DeliveryOrderDto;
import com.example.delivery_service.dto.SupportTicketDto;
import com.example.delivery_service.dto.UserDto;
import com.example.delivery_service.repository.CourierRepository;
import com.example.delivery_service.repository.DeliveryOrderRepository;
import com.example.delivery_service.repository.SupportTicketRepository;
import com.example.delivery_service.repository.UserRepository;
import com.example.delivery_service.service.CourierService;
import com.example.delivery_service.service.OrderService;
import com.example.delivery_service.service.SupportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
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
     */
    @GetMapping("/users")
    public List<UserDto> getAllUsers() {
        System.out.println("🔍 AdminController: запрос на /api/admin/users");
        return userRepository.findAll().stream()
                .map(UserDto::fromEntity)
                .collect(Collectors.toList());
    }

    /**
     * Получить список всех курьеров с координатами
     */
    @GetMapping("/couriers")
    public List<CourierDto> getAllCouriers() {
        System.out.println("🔍 AdminController: запрос на /api/admin/couriers");
        System.out.println("🔍 Количество курьеров в БД: " + courierRepository.count());
        
        List<CourierDto> result = courierRepository.findAll().stream()
                .map(CourierService::toDto)
                .collect(Collectors.toList());
        
        System.out.println("🔍 Возвращаю " + result.size() + " курьеров");
        return result;
    }

    /**
     * Получить список всех заказов
     */
    @GetMapping("/orders")
    public List<DeliveryOrderDto> getAllOrders() {
        System.out.println("🔍 AdminController: запрос на /api/admin/orders");
        return orderRepository.findAll().stream()
                .map(OrderService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Получить все тикеты поддержки
     */
    @GetMapping("/support/tickets")
    public List<SupportTicketDto> getAllSupportTickets() {
        System.out.println("🔍 AdminController: запрос на /api/admin/support/tickets");
        return supportTicketRepository.findAll().stream()
                .map(SupportService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Статистика для админ-панели
     */
    @GetMapping("/stats")
    public AdminStats getStats() {
        System.out.println("🔍 AdminController: запрос на /api/admin/stats");
        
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
