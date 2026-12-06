package com.campus.radar.user.dto;

import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.Role;
import com.campus.radar.user.modele.User;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String displayName,
        String filiere,
        int niveau,
        Role role,
        AccountStatus status,
        String rejectionReason
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getDisplayName(),
                user.getFiliere(),
                user.getNiveau(),
                user.getRole(),
                user.getStatus(),
                user.getRejectionReason()
        );
    }
}
