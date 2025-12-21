package com.example.delivery_service.controller;

import com.example.delivery_service.dto.CourierDto;
import com.example.delivery_service.entity.Courier;
import com.example.delivery_service.repository.CourierRepository;
import com.example.delivery_service.service.CourierService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/couriers")
public class CourierController {
    
    private final CourierRepository courierRepository;

    public CourierController(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    /**
     * Получить всех курьеров (публичный эндпоинт для отображения на карте)
     */
    @GetMapping
    public List<CourierDto> getAllCouriers(
            @RequestParam(required = false) Courier.Status status
    ) {
        if (status != null) {
            return courierRepository.findByStatus(status).stream()
                    .map(CourierService::toDto)
                    .collect(Collectors.toList());
        }
        return courierRepository.findAll().stream()
                .map(CourierService::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Получить конкретного курьера по ID
     */
    @GetMapping("/{id}")
    public CourierDto getCourier(@PathVariable Long id) {
        Courier courier = courierRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Курьер не найден"));
        return CourierService.toDto(courier);
    }

/**
 * Обновить координаты курьера (для симуляции движения)
 */
@PutMapping("/{id}/location")
public CourierDto updateLocation(
        @PathVariable Long id,
        @RequestBody LocationUpdateRequest request
) {
    Courier courier = courierRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Курьер не найден"));
    
    // ПРОВЕРКА: обновляем только если значения НЕ null
    if (request.latitude() != null) {
        courier.setLatitude(request.latitude());
    }
    if (request.longitude() != null) {
        courier.setLongitude(request.longitude());
    }
    
    // Дополнительная валидация: координаты в пределах Бишкека (опционально)
    if (courier.getLatitude() != null && courier.getLongitude() != null) {
        if (courier.getLatitude() < 42.8 || courier.getLatitude() > 42.95 ||
            courier.getLongitude() < 74.5 || courier.getLongitude() > 74.65) {
            throw new IllegalArgumentException("Координаты вне зоны обслуживания (Бишкек)");
        }
    }
    
    courierRepository.save(courier);
    
    System.out.println("📍 Координаты курьера #" + id + " обновлены: " 
            + courier.getLatitude() + ", " + courier.getLongitude());
    
    return CourierService.toDto(courier);
}


    // DTO для обновления координат
    public record LocationUpdateRequest(Double latitude, Double longitude) {}
}
