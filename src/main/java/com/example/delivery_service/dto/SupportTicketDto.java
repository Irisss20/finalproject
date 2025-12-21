package com.example.delivery_service.dto;

import com.example.delivery_service.entity.SupportTicket;
import java.time.LocalDateTime;

public class SupportTicketDto {
    private Long id;
    private String subject;
    private String message;
    private String aiResponse;  // НОВОЕ
    private SupportTicket.Status status;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;  // НОВОЕ

    public SupportTicketDto() {}
    
    public SupportTicketDto(Long id, String subject, String message, String aiResponse,
                           SupportTicket.Status status, LocalDateTime createdAt, LocalDateTime respondedAt) {
        this.id = id;
        this.subject = subject;
        this.message = message;
        this.aiResponse = aiResponse;
        this.status = status;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getAiResponse() { return aiResponse; }
    public void setAiResponse(String aiResponse) { this.aiResponse = aiResponse; }
    public SupportTicket.Status getStatus() { return status; }
    public void setStatus(SupportTicket.Status status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getRespondedAt() { return respondedAt; }
    public void setRespondedAt(LocalDateTime respondedAt) { this.respondedAt = respondedAt; }
}
