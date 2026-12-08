package com.campus.radar.moderation.dto;

import com.campus.radar.moderation.modele.ReportReason;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateReportRequest(
        UUID targetUserId,
        UUID targetSlotId,
        @NotNull ReportReason reason,
        @Size(max = 500) String comment
) {
}
