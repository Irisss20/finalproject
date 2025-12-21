package com.example.delivery_service.service;

import com.example.delivery_service.dto.SupportTicketDto;
import com.example.delivery_service.entity.SupportTicket;
import com.example.delivery_service.entity.User;
import com.example.delivery_service.repository.SupportTicketRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SupportService {
    private final SupportTicketRepository supportTicketRepository;
    private final AIService aiService;  // НОВОЕ

    public SupportService(SupportTicketRepository supportTicketRepository, AIService aiService) {
        this.supportTicketRepository = supportTicketRepository;
        this.aiService = aiService;
    }

    public SupportTicketDto create(User user, String subject, String message) {
        SupportTicket ticket = new SupportTicket();
        ticket.setUser(user);
        ticket.setSubject(subject);
        ticket.setMessage(message);
        ticket.setStatus(SupportTicket.Status.OPEN);
        ticket.setCreatedAt(LocalDateTime.now());
        
        // НОВОЕ: Генерируем ИИ-ответ автоматически
        String aiResponse = aiService.generateResponse(subject, message);
        ticket.setAiResponse(aiResponse);
        ticket.setRespondedAt(LocalDateTime.now());
        ticket.setStatus(SupportTicket.Status.IN_PROGRESS);  // Автоответ = в обработке
        
        SupportTicket saved = supportTicketRepository.save(ticket);
        
        System.out.println("📧 Тикет создан: #" + saved.getId() + " от " + user.getEmail());
        System.out.println("🤖 ИИ-ответ: " + aiResponse.substring(0, Math.min(100, aiResponse.length())) + "...");
        
        return toDto(saved);
    }

    public List<SupportTicketDto> findByUser(User user) {
        return supportTicketRepository.findByUser(user).stream()
                .map(SupportService::toDto)
                .collect(Collectors.toList());
    }

    public static SupportTicketDto toDto(SupportTicket t) {
        return new SupportTicketDto(
            t.getId(), 
            t.getSubject(), 
            t.getMessage(), 
            t.getAiResponse(),      // НОВОЕ
            t.getStatus(), 
            t.getCreatedAt(),
            t.getRespondedAt()       // НОВОЕ
        );
    }
}
