package com.campus.radar.slot.dto;

import com.campus.radar.slot.modele.StudySlot;
import com.campus.radar.slot.modele.SlotStatus;

import java.time.Instant;
import java.util.UUID;

public record SlotResponse(
        UUID id,
        UUID authorId,
        String authorDisplayName,
        String filiere,
        int niveau,
        String subject,
        UUID locationId,
        String locationName,
        SlotStatus status,
        Instant startTime,
        Instant endTime,
        String note,
        int maxParticipants,
        long remainingParticipants,
        Instant createdAt
) {
    public static SlotResponse from(StudySlot slot, long remaining, boolean showPrivateDetails) {
        return new SlotResponse(
                slot.getId(),
                slot.getAuthor().getId(),
                slot.getAuthor().getDisplayName(),
                slot.getAuthor().getFiliere(),
                slot.getAuthor().getNiveau(),
                slot.getSubject(),
                showPrivateDetails ? slot.getLocation().getId() : null,
                showPrivateDetails ? slot.getLocation().getName() : null,
                slot.getStatus(),
                slot.getStartTime(),
                slot.getEndTime(),
                showPrivateDetails ? slot.getNote() : null,
                slot.getMaxParticipants(),
                remaining,
                slot.getCreatedAt()
        );
    }
}
