package com.campus.radar.slot.dto;

import com.campus.radar.slot.modele.SlotStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record SlotRequest(
        @NotBlank @Size(max = 100) String subject,
        @NotNull UUID locationId,
        @NotNull SlotStatus status,
        @NotNull Instant startTime,
        @NotNull Instant endTime,
        @Size(max = 500) String note,
        @Min(1) @Max(10) int maxParticipants
) {
    @AssertTrue(message = "endTime doit être après startTime")
    public boolean isEndAfterStart() {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }
}
