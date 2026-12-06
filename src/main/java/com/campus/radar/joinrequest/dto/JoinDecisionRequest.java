package com.campus.radar.joinrequest.dto;

import jakarta.validation.constraints.NotNull;

public record JoinDecisionRequest(@NotNull Decision decision) {
    public enum Decision {
        ACCEPT,
        DECLINE
    }
}
