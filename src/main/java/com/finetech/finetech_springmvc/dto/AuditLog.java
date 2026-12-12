package com.finetech.finetech_springmvc.dto;

import java.time.LocalDateTime;

public class AuditLog {
    private Long auditId;
    private String transactionRef;
    private String eventType;
    private String encryptedPayload;
    private String actorId;
    private LocalDateTime createdAt;

    public AuditLog(Long auditId, String transactionRef, String eventType, String encryptedPayload, String actorId, LocalDateTime createdAt) {
        this.auditId = auditId;
        this.transactionRef = transactionRef;
        this.eventType = eventType;
        this.encryptedPayload = encryptedPayload;
        this.actorId = actorId;
        this.createdAt = createdAt;
    }

    public Long getAuditId() { return auditId; }
    public String getTransactionRef() { return transactionRef; }
    public String getEventType() { return eventType; }
    public String getEncryptedPayload() { return encryptedPayload; }
    public String getActorId() { return actorId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
