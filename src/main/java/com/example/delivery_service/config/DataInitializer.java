package com.example.delivery_service.config;

import com.example.delivery_service.entity.*;
import com.example.delivery_service.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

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
    System.out.println("🏪 Создаю места с реальными адресами из 2ГИС...");
    
    // МАГАЗИН 1: Глобус (реальный филиал)
    Place shop1 = new Place();
    shop1.setName("Глобус");
    shop1.setType(Place.PlaceType.SHOP);
    shop1.setCity("Бишкек");
    shop1.setStreet("пр. Шабдан Баатыра");
    shop1.setHouse("41Б");
    shop1.setLatitude(42.8746);
    shop1.setLongitude(74.5698);
    placeRepository.save(shop1);

    // МАГАЗИН 2: Народный (реальный адрес)
    Place shop2 = new Place();
    shop2.setName("Народный");
    shop2.setType(Place.PlaceType.SHOP);
    shop2.setCity("Бишкек");
    shop2.setStreet("ул. Токтогула");
    shop2.setHouse("112");
    shop2.setLatitude(42.8690);
    shop2.setLongitude(74.5950);
    placeRepository.save(shop2);

    // РЕСТОРАН 1: Sky Baku Steak House (реальный популярный ресторан)
    Place restaurant1 = new Place();
    restaurant1.setName("Sky Baku Steak House");
    restaurant1.setType(Place.PlaceType.RESTAURANT);
    restaurant1.setCity("Бишкек");
    restaurant1.setStreet("ул. Киевская");
    restaurant1.setHouse("62");
    restaurant1.setLatitude(42.8800);
    restaurant1.setLongitude(74.5890);
    placeRepository.save(restaurant1);

    // РЕСТОРАН 2: Nakta (реальный этно-ресторан)
    Place restaurant2 = new Place();
    restaurant2.setName("Nakta");
    restaurant2.setType(Place.PlaceType.RESTAURANT);
    restaurant2.setCity("Бишкек");
    restaurant2.setStreet("ул. Мадиева");
    restaurant2.setHouse("71а");
    restaurant2.setLatitude(42.8745);
    restaurant2.setLongitude(74.6010);
    placeRepository.save(restaurant2);

    System.out.println("✅ Создано 4 места с реальными адресами");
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

                // ТОВАРЫ ДЛЯ ГЛОБУСА
                if (shop1 != null) {
                    createProduct("Молоко 3.2% 1л", "Свежее коровье молоко", 85.0, 1.0, shop1, productRepository);
                    createProduct("Хлеб белый", "Свежий белый хлеб", 35.0, 0.5, shop1, productRepository);
                    createProduct("Яйца 10шт", "Куриные яйца С1", 120.0, 0.6, shop1, productRepository);
                    createProduct("Масло подсолнечное 1л", "Рафинированное масло", 180.0, 0.9, shop1, productRepository);
                    createProduct("Сахар 1кг", "Белый сахар-песок", 95.0, 1.0, shop1, productRepository);
                    createProduct("Рис 1кг", "Длиннозерный рис", 110.0, 1.0, shop1, productRepository);
                    createProduct("Кефир 1л", "Кисломолочный продукт", 90.0, 1.0, shop1, productRepository);
                    createProduct("Сметана 20% 400г", "Натуральная сметана", 150.0, 0.4, shop1, productRepository);
                    System.out.println("   ✅ Глобус: 8 товаров");
                }

                // ТОВАРЫ ДЛЯ НАРОДНОГО
                if (shop2 != null) {
                    createProduct("Гречка 1кг", "Ядрица высший сорт", 130.0, 1.0, shop2, productRepository);
                    createProduct("Макароны 500г", "Вермишель группа А", 65.0, 0.5, shop2, productRepository);
                    createProduct("Мука 2кг", "Пшеничная мука высший сорт", 140.0, 2.0, shop2, productRepository);
                    createProduct("Соль 1кг", "Поваренная соль", 25.0, 1.0, shop2, productRepository);
                    createProduct("Чай черный 100г", "Байховый чай", 180.0, 0.1, shop2, productRepository);
                    createProduct("Кофе растворимый 100г", "Сублимированный кофе", 450.0, 0.1, shop2, productRepository);
                    System.out.println("   ✅ Народный: 6 товаров");
                }

               // ТОВАРЫ ДЛЯ SKY BAKU STEAK HOUSE (вместо Фараби)
if (restaurant1 != null) {
    createProduct("Стейк Рибай 300г", "Мраморная говядина на гриле", 1200.0, 0.3, restaurant1, productRepository);
    createProduct("Стейк Филе Миньон 250г", "Нежнейшее филе говядины", 1400.0, 0.25, restaurant1, productRepository);
    createProduct("Люля-кебаб", "Традиционный азербайджанский кебаб", 450.0, 0.4, restaurant1, productRepository);
    createProduct("Долма", "Виноградные листья с начинкой", 380.0, 0.35, restaurant1, productRepository);
    createProduct("Кутаб с мясом", "Азербайджанская лепёшка с мясом", 320.0, 0.3, restaurant1, productRepository);
    createProduct("Гранатовый фреш 300мл", "Свежевыжатый сок граната", 350.0, 0.3, restaurant1, productRepository);
    createProduct("Пахлава", "Традиционный десерт с орехами и мёдом", 280.0, 0.2, restaurant1, productRepository);
    createProduct("Чай азербайджанский", "Чёрный чай в армуду", 150.0, 0.2, restaurant1, productRepository);
    System.out.println("   ✅ Sky Baku Steak House: 8 блюд");
}

// БЛЮДА ДЛЯ NAKTA (вместо Coffee Relax)
if (restaurant2 != null) {
    createProduct("Бешбармак", "Традиционное кыргызское блюдо", 650.0, 1.0, restaurant2, productRepository);
    createProduct("Ашлянфу", "Холодное блюдо с лапшой", 280.0, 0.6, restaurant2, productRepository);
    createProduct("Курут", "Солёный сушёный творог", 150.0, 0.1, restaurant2, productRepository);
    createProduct("Лагман по-кыргызски", "Лапша с мясом и овощами", 420.0, 0.8, restaurant2, productRepository);
    createProduct("Манты 4шт", "Паровые манты с мясом", 350.0, 0.5, restaurant2, productRepository);
    createProduct("Боорсок с мёдом", "Жареные хлебцы с мёдом", 220.0, 0.3, restaurant2, productRepository);
    createProduct("Максым 0.5л", "Традиционный кыргызский напиток", 180.0, 0.5, restaurant2, productRepository);
    createProduct("Жарма", "Каша из дроблёной пшеницы", 250.0, 0.4, restaurant2, productRepository);
    createProduct("Куурдак", "Жареное мясо с картофелем", 550.0, 0.7, restaurant2, productRepository);
    createProduct("Чак-чак", "Десерт с мёдом и орехами", 320.0, 0.3, restaurant2, productRepository);
    System.out.println("   ✅ Nakta: 10 блюд национальной кухни");
}


                System.out.println("✅ Всего создано 32 товара");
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

    // Вспомогательный метод для создания товара
    private void createProduct(String name, String description, Double price, 
                               Double weightKg, Place place, ProductRepository productRepository) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(price);
        product.setWeightKg(weightKg);
        product.setPlace(place);
        productRepository.save(product);
    }
}