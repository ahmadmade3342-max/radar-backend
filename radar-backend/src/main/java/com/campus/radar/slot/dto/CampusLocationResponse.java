package com.campus.radar.slot.dto;

import com.campus.radar.slot.modele.CampusLocation;

import java.util.UUID;

public record CampusLocationResponse(UUID id, String name) {
    public static CampusLocationResponse from(CampusLocation location) {
        return new CampusLocationResponse(location.getId(), location.getName());
    }
}
