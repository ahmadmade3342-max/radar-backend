package com.campus.radar.joinrequest.dto;

import com.campus.radar.joinrequest.modele.JoinRequest;
import com.campus.radar.joinrequest.modele.JoinRequestStatus;

import java.time.Instant;
import java.util.UUID;

public record JoinRequestResponse(
        UUID id,
        UUID slotId,
        UUID studentId,
        String studentDisplayName,
        String filiere,
        int niveau,
        JoinRequestStatus status,
        Instant createdAt,
        Instant decidedAt
) {
    public static JoinRequestResponse from(JoinRequest request) {
        return new JoinRequestResponse(
                request.getId(),
                request.getSlot().getId(),
                request.getStudent().getId(),
                request.getStudent().getDisplayName(),
                request.getStudent().getFiliere(),
                request.getStudent().getNiveau(),
                request.getStatus(),
                request.getCreatedAt(),
                request.getDecidedAt()
        );
    }
}
