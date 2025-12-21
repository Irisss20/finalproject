package com.example.delivery_service.service;

import com.example.delivery_service.dto.PaymentCardDto;
import com.example.delivery_service.dto.PaymentTransactionDto;
import com.example.delivery_service.entity.*;
import com.example.delivery_service.exception.ApiException;
import com.example.delivery_service.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    
    private final PaymentCardRepository cardRepository;
    private final PaymentTransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final DeliveryOrderRepository orderRepository;
    private final Random random = new Random();

    public PaymentService(
        PaymentCardRepository cardRepository,
        PaymentTransactionRepository transactionRepository,
        UserRepository userRepository,
        DeliveryOrderRepository orderRepository
    ) {
        this.cardRepository = cardRepository;
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    /**
     * Добавить платёжную карту (имитация)
     */
    @Transactional
    public PaymentCardDto addCard(Long userId, String cardNumber, String cardholderName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("Пользователь не найден"));
        
        // Валидация номера карты (простая проверка длины)
        if (cardNumber == null || cardNumber.length() < 16) {
            throw new ApiException("Неверный номер карты");
        }
        
        // Маскируем номер карты: **** **** **** 1234
        String masked = "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
        
        PaymentCard card = new PaymentCard();
        card.setUser(user);
        card.setMaskedCardNumber(masked);
        card.setCardholderName(cardholderName);
        card.setCreatedAt(LocalDateTime.now());
        
        // Если у пользователя нет карт — делаем эту картой по умолчанию
        List<PaymentCard> existingCards = cardRepository.findByUser(user);
        card.setDefault(existingCards.isEmpty());
        
        PaymentCard saved = cardRepository.save(card);
        
        System.out.println("💳 Карта добавлена: " + masked + " для пользователя " + user.getEmail());
        
        return toDto(saved);
    }

    /**
     * Получить список карт пользователя
     */
    public List<PaymentCardDto> getUserCards(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("Пользователь не найден"));
        
        return cardRepository.findByUser(user).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Имитация оплаты заказа
     * Для учебного проекта: 90% успех, 10% неудача
     */
    @Transactional
    public PaymentTransactionDto processPayment(Long orderId, Long cardId) {
        DeliveryOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException("Заказ не найден"));
        
        PaymentCard card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ApiException("Карта не найдена"));
        
        // Проверка что карта принадлежит пользователю заказа
        if (!card.getUser().getId().equals(order.getUser().getId())) {
            throw new ApiException("Карта не принадлежит пользователю");
        }
        
        // Вычисляем сумму заказа
        double amount = order.getItems().stream()
                .mapToDouble(OrderItem::getTotal)
                .sum();
        
        // ИМИТАЦИЯ: 90% успех, 10% неудача
        boolean success = random.nextInt(100) < 90;
        
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setOrder(order);
        transaction.setCard(card);
        transaction.setAmount(amount);
        transaction.setStatus(success ? PaymentTransaction.Status.SUCCESS : PaymentTransaction.Status.FAILED);
        transaction.setCreatedAt(LocalDateTime.now());
        
        PaymentTransaction saved = transactionRepository.save(transaction);
        
        if (success) {
            System.out.println("✅ Оплата успешна: заказ #" + orderId + ", сумма " + amount + " сом");
        } else {
            System.out.println("❌ Оплата отклонена: заказ #" + orderId + " (имитация ошибки)");
        }
        
        return toTransactionDto(saved);
    }

    /**
     * Получить транзакции заказа
     */
    public List<PaymentTransactionDto> getOrderTransactions(Long orderId) {
        DeliveryOrder order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ApiException("Заказ не найден"));
        
        return transactionRepository.findByOrder(order).stream()
                .map(this::toTransactionDto)
                .collect(Collectors.toList());
    }

    // DTO converters
    private PaymentCardDto toDto(PaymentCard card) {
        return new PaymentCardDto(
            card.getId(),
            card.getUser().getId(),
            card.getMaskedCardNumber(),
            card.getCardholderName(),
            card.getCreatedAt(),
            card.isDefault()
        );
    }

    private PaymentTransactionDto toTransactionDto(PaymentTransaction t) {
        return new PaymentTransactionDto(
            t.getId(),
            t.getOrder().getId(),
            t.getCard().getId(),
            t.getAmount(),
            t.getStatus(),
            t.getCreatedAt()
        );
    }
}
