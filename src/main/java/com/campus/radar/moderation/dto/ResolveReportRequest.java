package com.campus.radar.moderation.dto;

import com.campus.radar.moderation.modele.ReportDecision;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ResolveReportRequest(
        @NotNull ReportDecision decision,
        @Size(max = 500) String details
) {
}
