package com.campus.radar.moderation.dto;

import com.campus.radar.moderation.modele.AuditLog;

import java.time.Instant;
import java.util.UUID;

public record AuditLogResponse(
        UUID id,
        UUID adminId,
        String action,
        UUID targetUserId,
        String details,
        Instant createdAt
) {
    public static AuditLogResponse from(AuditLog entry) {
        return new AuditLogResponse(
                entry.getId(),
                entry.getAdmin().getId(),
                entry.getAction(),
                entry.getTargetUser() == null ? null : entry.getTargetUser().getId(),
                entry.getDetails(),
                entry.getCreatedAt()
        );
    }
}
