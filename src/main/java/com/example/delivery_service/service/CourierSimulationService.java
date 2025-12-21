package com.example.delivery_service.service;

import com.example.delivery_service.dto.CourierLocationUpdate;
import com.example.delivery_service.entity.Courier;
import com.example.delivery_service.repository.CourierRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
public class CourierSimulationService {
    
    private final CourierRepository courierRepository;
    private final SimpMessagingTemplate messagingTemplate;  // НОВОЕ
    private final Random random = new Random();

    public CourierSimulationService(CourierRepository courierRepository, 
                                   SimpMessagingTemplate messagingTemplate) {
        this.courierRepository = courierRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Симуляция движения курьера
     */
    public double[][] generateRoute(double fromLat, double fromLon, double toLat, double toLon, int steps) {
        double[][] route = new double[steps][2];
        
        for (int i = 0; i < steps; i++) {
            double progress = (double) i / (steps - 1);
            double lat = fromLat + (toLat - fromLat) * progress + (random.nextDouble() - 0.5) * 0.001;
            double lon = fromLon + (toLon - fromLon) * progress + (random.nextDouble() - 0.5) * 0.001;
            
            route[i][0] = lat;
            route[i][1] = lon;
        }
        
        return route;
    }

    /**
     * Автоматическое обновление координат курьеров каждые 10 секунд
     * + отправка обновлений через WebSocket
     */
    @Scheduled(fixedRate = 10000)
    @Transactional
    public void simulateCourierMovement() {
        List<Courier> availableCouriers = courierRepository.findByStatus(Courier.Status.AVAILABLE);
        List<Courier> busyCouriers = courierRepository.findByStatus(Courier.Status.BUSY);
        
        // Симулируем движение BUSY курьеров
        for (Courier courier : busyCouriers) {
            if (courier.getLatitude() != null && courier.getLongitude() != null) {
                double deltaLat = (random.nextDouble() - 0.5) * 0.003;
                double deltaLon = (random.nextDouble() - 0.5) * 0.003;
                
                courier.setLatitude(courier.getLatitude() + deltaLat);
                courier.setLongitude(courier.getLongitude() + deltaLon);
                courierRepository.save(courier);
                
                // НОВОЕ: Отправляем обновление через WebSocket
                broadcastCourierUpdate(courier);
            }
        }
        
        // Симулируем небольшое движение AVAILABLE курьеров
        for (Courier courier : availableCouriers) {
            if (courier.getLatitude() != null && courier.getLongitude() != null) {
                double deltaLat = (random.nextDouble() - 0.5) * 0.0005;
                double deltaLon = (random.nextDouble() - 0.5) * 0.0005;
                
                courier.setLatitude(courier.getLatitude() + deltaLat);
                courier.setLongitude(courier.getLongitude() + deltaLon);
                courierRepository.save(courier);
                
                // НОВОЕ: Отправляем обновление через WebSocket
                broadcastCourierUpdate(courier);
            }
        }
        
        if (!busyCouriers.isEmpty() || !availableCouriers.isEmpty()) {
            System.out.println("🚴 Симуляция движения: обновлены координаты " 
                    + (busyCouriers.size() + availableCouriers.size()) + " курьеров (WebSocket broadcast)");
        }
    }

    /**
     * Отправка обновления координат через WebSocket
     */
    private void broadcastCourierUpdate(Courier courier) {
        CourierLocationUpdate update = new CourierLocationUpdate(
            courier.getId(),
            courier.getName(),
            courier.getLatitude(),
            courier.getLongitude(),
            courier.getStatus().name(),
            courier.getTransportType().name()
        );
        
        // Отправляем на топик /topic/courier-locations
        messagingTemplate.convertAndSend("/topic/courier-locations", update);
    }

    /**
     * Рассчитать расстояние между точками (Haversine)
     */
    public double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int EARTH_RADIUS_KM = 6371;
        
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Найти ближайшего доступного курьера
     */
    public Courier findNearestCourier(double latitude, double longitude) {
        List<Courier> available = courierRepository.findByStatus(Courier.Status.AVAILABLE);
        
        Courier nearest = null;
        double minDistance = Double.MAX_VALUE;
        
        for (Courier courier : available) {
            if (courier.getLatitude() != null && courier.getLongitude() != null) {
                double distance = calculateDistance(
                    latitude, longitude,
                    courier.getLatitude(), courier.getLongitude()
                );
                
                if (distance < minDistance) {
                    minDistance = distance;
                    nearest = courier;
                }
            }
        }
        
        return nearest;
    }
}
