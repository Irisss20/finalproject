package com.example.delivery_service.controller;

import com.example.delivery_service.dto.PaymentCardDto;
import com.example.delivery_service.dto.PaymentTransactionDto;
import com.example.delivery_service.service.PaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Добавить платёжную карту
     */
    @PostMapping("/cards")
    public PaymentCardDto addCard(@RequestBody @Valid AddCardRequest request) {
        return paymentService.addCard(
            request.userId(), 
            request.cardNumber(), 
            request.cardholderName()
        );
    }

    /**
     * Получить список карт пользователя
     */
    @GetMapping("/cards")
    public List<PaymentCardDto> getUserCards(@RequestParam Long userId) {
        return paymentService.getUserCards(userId);
    }

    /**
     * Оплатить заказ
     */
    @PostMapping("/charge")
    public PaymentTransactionDto chargeOrder(@RequestBody @Valid ChargeRequest request) {
        return paymentService.processPayment(request.orderId(), request.cardId());
    }

    /**
     * Получить транзакции заказа
     */
    @GetMapping("/transactions")
    public List<PaymentTransactionDto> getOrderTransactions(@RequestParam Long orderId) {
        return paymentService.getOrderTransactions(orderId);
    }

    // Request DTOs
    public record AddCardRequest(
        Long userId,
        @NotBlank(message = "Номер карты не может быть пустым") String cardNumber,
        @NotBlank(message = "Имя держателя не может быть пустым") String cardholderName
    ) {}

    public record ChargeRequest(
        Long orderId,
        Long cardId
    ) {}
}
