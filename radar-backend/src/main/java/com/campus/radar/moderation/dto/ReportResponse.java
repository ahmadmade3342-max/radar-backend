package com.campus.radar.moderation.dto;

import com.campus.radar.moderation.modele.Report;
import com.campus.radar.moderation.modele.ReportDecision;
import com.campus.radar.moderation.modele.ReportReason;
import com.campus.radar.moderation.modele.ReportStatus;

import java.time.Instant;
import java.util.UUID;

public record ReportResponse(
        UUID id,
        UUID reporterId,
        String reporterName,
        UUID targetUserId,
        String targetUserName,
        UUID targetSlotId,
        ReportReason reason,
        String comment,
        ReportStatus status,
        ReportDecision decision,
        Instant createdAt,
        Instant handledAt
) {
    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getReporter().getId(),
                report.getReporter().getDisplayName(),
                report.getTargetUser().getId(),
                report.getTargetUser().getDisplayName(),
                report.getTargetSlot() == null ? null : report.getTargetSlot().getId(),
                report.getReason(),
                report.getComment(),
                report.getStatus(),
                report.getDecision(),
                report.getCreatedAt(),
                report.getHandledAt()
        );
    }
}
