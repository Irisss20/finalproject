package com.example.delivery_service.config;

import com.example.delivery_service.entity.*;
import com.example.delivery_service.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    @Bean
public CommandLineRunner initData(
        UserRepository userRepository,
        CourierRepository courierRepository,
        PlaceRepository placeRepository,
        ProductRepository productRepository,
        PasswordEncoder passwordEncoder
) {
    return args -> {
        System.out.println("🔍 Проверка данных в БД...");
        
        boolean hasUsers = userRepository.count() > 0;
        boolean hasCouriers = courierRepository.count() > 0;
        boolean hasPlaces = placeRepository.count() > 0;
        boolean hasProducts = productRepository.count() > 0;

        // Если ВСЕ данные есть - пропускаем
        if (hasUsers && hasCouriers && hasPlaces && hasProducts) {
            System.out.println("✅ Все данные уже существуют, пропускаем инициализацию");
            System.out.println("📊 Users: " + userRepository.count());
            System.out.println("📊 Couriers: " + courierRepository.count());
            System.out.println("📊 Places: " + placeRepository.count());
            System.out.println("📊 Products: " + productRepository.count());
            return;
        }

        System.out.println("🚀 Инициализация недостающих данных...");

        // 1. СОЗДАЁМ ПОЛЬЗОВАТЕЛЕЙ (если их нет)
        if (!hasUsers) {
            System.out.println("👥 Создаю пользователей...");
            
            User admin = new User();
            admin.setEmail("admin@delivery.kg");
            admin.setName("Admin User");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);

            User user1 = new User();
            user1.setEmail("user1@test.kg");
            user1.setName("Айбек Турсунов");
            user1.setPassword(passwordEncoder.encode("user123"));
            user1.setRole(User.Role.USER);
            userRepository.save(user1);

            User user2 = new User();
            user2.setEmail("user2@test.kg");
            user2.setName("Назира Бекова");
            user2.setPassword(passwordEncoder.encode("user123"));
            user2.setRole(User.Role.USER);
            userRepository.save(user2);

            User courierUser1 = new User();
            courierUser1.setEmail("courier1@delivery.kg");
            courierUser1.setName("Курьер Асан");
            courierUser1.setPassword(passwordEncoder.encode("courier123"));
            courierUser1.setRole(User.Role.COURIER);
            userRepository.save(courierUser1);

            User courierUser2 = new User();
            courierUser2.setEmail("courier2@delivery.kg");
            courierUser2.setName("Курьер Улан");
            courierUser2.setPassword(passwordEncoder.encode("courier123"));
            courierUser2.setRole(User.Role.COURIER);
            userRepository.save(courierUser2);

            User courierUser3 = new User();
            courierUser3.setEmail("courier3@delivery.kg");
            courierUser3.setName("Курьер Гульнара");
            courierUser3.setPassword(passwordEncoder.encode("courier123"));
            courierUser3.setRole(User.Role.COURIER);
            userRepository.save(courierUser3);

            System.out.println("✅ Создано 6 пользователей");
        } else {
            System.out.println("⏭️ Пользователи уже есть, пропускаю");
        }

        // 2. СОЗДАЁМ КУРЬЕРОВ (если их нет)
        if (!hasCouriers) {
            System.out.println("🚴 Создаю курьеров...");
            
            Courier courier1 = new Courier();
            courier1.setName("Асан (пеший)");
            courier1.setTransportType(Courier.TransportType.FOOT);
            courier1.setStatus(Courier.Status.AVAILABLE);
            courier1.setLatitude(42.8746);
            courier1.setLongitude(74.5698);
            courierRepository.save(courier1);

            Courier courier2 = new Courier();
            courier2.setName("Улан (велосипед)");
            courier2.setTransportType(Courier.TransportType.BIKE);
            courier2.setStatus(Courier.Status.AVAILABLE);
            courier2.setLatitude(42.8820);
            courier2.setLongitude(74.5850);
            courierRepository.save(courier2);

            Courier courier3 = new Courier();
            courier3.setName("Гульнара (авто)");
            courier3.setTransportType(Courier.TransportType.CAR);
            courier3.setStatus(Courier.Status.BUSY);
            courier3.setLatitude(42.8650);
            courier3.setLongitude(74.6050);
            courierRepository.save(courier3);

            Courier courier4 = new Courier();
            courier4.setName("Бекзат (авто)");
            courier4.setTransportType(Courier.TransportType.CAR);
            courier4.setStatus(Courier.Status.AVAILABLE);
            courier4.setLatitude(42.8900);
            courier4.setLongitude(74.5700);
            courierRepository.save(courier4);

            Courier courier5 = new Courier();
            courier5.setName("Айгуль (велосипед)");
            courier5.setTransportType(Courier.TransportType.BIKE);
            courier5.setStatus(Courier.Status.OFFLINE);
            courier5.setLatitude(42.8550);
            courier5.setLongitude(74.6100);
            courierRepository.save(courier5);

            System.out.println("✅ Создано 5 курьеров");
        } else {
            System.out.println("⏭️ Курьеры уже есть, пропускаю");
        }

        // 3. СОЗДАЁМ МЕСТА (если их нет)
        if (!hasPlaces) {
            System.out.println("🏪 Создаю места...");
            
            Place shop1 = new Place();
            shop1.setName("Глобус");
            shop1.setType(Place.PlaceType.SHOP);
            shop1.setCity("Бишкек");
            shop1.setStreet("пр. Чуй");
            shop1.setHouse("89");
            shop1.setLatitude(42.8758);
            shop1.setLongitude(74.6123);
            placeRepository.save(shop1);

            Place shop2 = new Place();
            shop2.setName("Народный");
            shop2.setType(Place.PlaceType.SHOP);
            shop2.setCity("Бишкек");
            shop2.setStreet("ул. Московская");
            shop2.setHouse("124");
            shop2.setLatitude(42.8690);
            shop2.setLongitude(74.5950);
            placeRepository.save(shop2);

            Place restaurant1 = new Place();
            restaurant1.setName("Фараби");
            restaurant1.setType(Place.PlaceType.RESTAURANT);
            restaurant1.setCity("Бишкек");
            restaurant1.setStreet("ул. Абдрахманова");
            restaurant1.setHouse("170");
            restaurant1.setLatitude(42.8800);
            restaurant1.setLongitude(74.5890);
            placeRepository.save(restaurant1);

            Place restaurant2 = new Place();
            restaurant2.setName("Coffee Relax");
            restaurant2.setType(Place.PlaceType.RESTAURANT);
            restaurant2.setCity("Бишкек");
            restaurant2.setStreet("пр. Манаса");
            restaurant2.setHouse("45");
            restaurant2.setLatitude(42.8745);
            restaurant2.setLongitude(74.6010);
            placeRepository.save(restaurant2);

            System.out.println("✅ Создано 4 места");
        } else {
            System.out.println("⏭️ Места уже есть, пропускаю");
        }

        // 4. СОЗДАЁМ ТОВАРЫ (если их нет)
        if (!hasProducts && hasPlaces) {
            System.out.println("📦 Создаю товары...");
            
            Place shop1 = placeRepository.findByNameContainingIgnoreCase("Глобус").stream().findFirst().orElse(null);
            Place shop2 = placeRepository.findByNameContainingIgnoreCase("Народный").stream().findFirst().orElse(null);
            Place restaurant1 = placeRepository.findByNameContainingIgnoreCase("Фараби").stream().findFirst().orElse(null);
            Place restaurant2 = placeRepository.findByNameContainingIgnoreCase("Coffee").stream().findFirst().orElse(null);

            if (shop1 != null) {
                Product product1 = new Product();
                product1.setName("Хлеб");
                product1.setDescription("Свежий хлеб");
                product1.setPrice(35.0);
                product1.setWeightKg(0.5);
                product1.setPlace(shop1);
                productRepository.save(product1);

                Product product2 = new Product();
                product2.setName("Молоко");
                product2.setDescription("Молоко 1л");
                product2.setPrice(80.0);
                product2.setWeightKg(1.0);
                product2.setPlace(shop1);
                productRepository.save(product2);
            }

            if (shop2 != null) {
                Product product3 = new Product();
                product3.setName("Яйца");
                product3.setDescription("10 шт");
                product3.setPrice(120.0);
                product3.setWeightKg(0.6);
                product3.setPlace(shop2);
                productRepository.save(product3);
            }

            if (restaurant1 != null) {
                Product product4 = new Product();
                product4.setName("Лагман");
                product4.setDescription("Традиционный лагман");
                product4.setPrice(250.0);
                product4.setWeightKg(0.8);
                product4.setPlace(restaurant1);
                productRepository.save(product4);
            }

            if (restaurant2 != null) {
                Product product5 = new Product();
                product5.setName("Капучино");
                product5.setDescription("Большой капучино");
                product5.setPrice(150.0);
                product5.setWeightKg(0.3);
                product5.setPlace(restaurant2);
                productRepository.save(product5);
            }

            System.out.println("✅ Создано 5 товаров");
        } else if (!hasPlaces) {
            System.out.println("⏭️ Товары пропущены (сначала нужны места)");
        } else {
            System.out.println("⏭️ Товары уже есть, пропускаю");
        }

        System.out.println("🎉 Инициализация завершена!");
        System.out.println("📧 Тестовые аккаунты:");
        System.out.println("   ADMIN: admin@delivery.kg / admin123");
        System.out.println("   USER:  user1@test.kg / user123");
        System.out.println("   COURIER: courier1@delivery.kg / courier123");
    };
}

}
