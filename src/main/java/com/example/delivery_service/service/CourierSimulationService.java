package com.example.delivery_service.service;

import com.example.delivery_service.entity.Courier;
import com.example.delivery_service.repository.CourierRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;

@Service
public class CourierSimulationService {
    
    private final CourierRepository courierRepository;
    private final Random random = new Random();

    public CourierSimulationService(CourierRepository courierRepository) {
        this.courierRepository = courierRepository;
    }

    /**
     * Симуляция движения курьера: генерация промежуточных точек от A до B
     * 
     * @param fromLat начальная широта
     * @param fromLon начальная долгота
     * @param toLat конечная широта
     * @param toLon конечная долгота
     * @param steps количество шагов (промежуточных точек)
     * @return массив координат [lat, lon]
     */
    public double[][] generateRoute(double fromLat, double fromLon, double toLat, double toLon, int steps) {
        double[][] route = new double[steps][2];
        
        for (int i = 0; i < steps; i++) {
            double progress = (double) i / (steps - 1); // 0.0 -> 1.0
            
            // Линейная интерполяция с небольшим случайным отклонением
            double lat = fromLat + (toLat - fromLat) * progress + (random.nextDouble() - 0.5) * 0.001;
            double lon = fromLon + (toLon - fromLon) * progress + (random.nextDouble() - 0.5) * 0.001;
            
            route[i][0] = lat;
            route[i][1] = lon;
        }
        
        return route;
    }

    /**
     * Автоматическое обновление координат курьеров каждые 10 секунд
     * Симулирует движение в случайном направлении (для демонстрации)
     */
    @Scheduled(fixedRate = 10000) // Каждые 10 секунд
    @Transactional
    public void simulateCourierMovement() {
        List<Courier> availableCouriers = courierRepository.findByStatus(Courier.Status.AVAILABLE);
        List<Courier> busyCouriers = courierRepository.findByStatus(Courier.Status.BUSY);
        
        // Симулируем движение BUSY курьеров (они доставляют заказы)
        for (Courier courier : busyCouriers) {
            if (courier.getLatitude() != null && courier.getLongitude() != null) {
                // Движение на случайное расстояние (имитация доставки)
                double deltaLat = (random.nextDouble() - 0.5) * 0.003; // ~300 метров
                double deltaLon = (random.nextDouble() - 0.5) * 0.003;
                
                courier.setLatitude(courier.getLatitude() + deltaLat);
                courier.setLongitude(courier.getLongitude() + deltaLon);
                courierRepository.save(courier);
            }
        }
        
        // Симулируем небольшое движение AVAILABLE курьеров (они ожидают)
        for (Courier courier : availableCouriers) {
            if (courier.getLatitude() != null && courier.getLongitude() != null) {
                // Небольшое движение на месте
                double deltaLat = (random.nextDouble() - 0.5) * 0.0005; // ~50 метров
                double deltaLon = (random.nextDouble() - 0.5) * 0.0005;
                
                courier.setLatitude(courier.getLatitude() + deltaLat);
                courier.setLongitude(courier.getLongitude() + deltaLon);
                courierRepository.save(courier);
            }
        }
        
        if (!busyCouriers.isEmpty() || !availableCouriers.isEmpty()) {
            System.out.println("🚴 Симуляция движения: обновлены координаты " 
                    + (busyCouriers.size() + availableCouriers.size()) + " курьеров");
        }
    }

    /**
     * Рассчитать примерное расстояние между двумя точками (формула Haversine)
     * 
     * @return расстояние в километрах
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
     * Найти ближайшего доступного курьера к точке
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
