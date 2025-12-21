package com.example.delivery_service.service;

import com.example.delivery_service.entity.ChatMessage;
import com.example.delivery_service.entity.DeliveryOrder;
import com.example.delivery_service.entity.ChatMessage.SenderType;
import com.example.delivery_service.repository.ChatMessageRepository;
import com.example.delivery_service.repository.DeliveryOrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {
    private final ChatMessageRepository chatRepo;
    private final DeliveryOrderRepository orderRepo;

    public ChatService(ChatMessageRepository chatRepo, DeliveryOrderRepository orderRepo) {
        this.chatRepo = chatRepo;
        this.orderRepo = orderRepo;
    }

    @Transactional
    public void sendUserMessage(Long orderId, String message) {
        DeliveryOrder order = orderRepo.findById(orderId).orElseThrow();
        ChatMessage userMsg = new ChatMessage();
        userMsg.setOrder(order);
        userMsg.setSenderType(SenderType.USER);
        userMsg.setMessage(message);
        userMsg.setCreatedAt(LocalDateTime.now());
        chatRepo.save(userMsg);

        // Симуляция ответа курьера-бота по статусу заказа (ОБНОВЛЕНО под новые статусы)
        ChatMessage botMsg = new ChatMessage();
        botMsg.setOrder(order);
        botMsg.setSenderType(SenderType.COURIER_BOT);
        botMsg.setCreatedAt(LocalDateTime.now().plusSeconds(1));
        
        String botText = switch (order.getStatus()) {
            case CREATED -> "Ваш заказ создан, ищем курьера...";
            case SEARCHING_COURIER -> "Ищем свободного курьера для вашего заказа...";
            case ASSIGNED -> "Курьер найден и назначен на ваш заказ!";
            case MOVING_TO_PICKUP -> "Курьер движется к месту получения заказа. Ожидание: " 
                    + order.getEstimatedMinutes() + " мин.";
            case PICKED_UP -> "Курьер забрал ваш заказ и направляется к вам!";
            case MOVING_TO_DELIVERY -> "Курьер в пути к вам с заказом. Примерное время: " 
                    + order.getEstimatedMinutes() + " мин.";
            case WAITING_CLIENT -> "Курьер ждёт вас у двери!";
            case DELIVERED -> "Заказ успешно доставлен! Приятного аппетита!";
            case CANCELED -> "Ваш заказ был отменён.";
        };
        
        botMsg.setMessage(botText);
        chatRepo.save(botMsg);
    }

    public List<ChatMessage> getHistory(Long orderId) {
        DeliveryOrder order = orderRepo.findById(orderId).orElseThrow();
        return chatRepo.findByOrderOrderByCreatedAtAsc(order);
    }
}
