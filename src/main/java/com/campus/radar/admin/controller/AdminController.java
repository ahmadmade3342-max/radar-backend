package com.campus.radar.admin.controller;

import com.campus.radar.admin.dto.AdminActionRequest;
import com.campus.radar.admin.dto.RejectUserRequest;
import com.campus.radar.admin.service.AdminService;
import com.campus.radar.user.dto.UserResponse;
import com.campus.radar.user.modele.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/pending")
    public List<UserResponse> pendingUsers() {
        return adminService.findPendingUsers();
    }

    @PostMapping("/{userId}/approve")
    public UserResponse approveUser(
            @AuthenticationPrincipal User admin,
            @PathVariable UUID userId
    ) {
        return adminService.approveUser(admin.getId(), userId);
    }

    @PostMapping("/{userId}/reject")
    public UserResponse rejectUser(
            @AuthenticationPrincipal User admin,
            @PathVariable UUID userId,
            @Valid @RequestBody RejectUserRequest request
    ) {
        return adminService.rejectUser(admin.getId(), userId, request.reason());
    }

    @PostMapping("/{userId}/suspend")
    public UserResponse suspendUser(
            @AuthenticationPrincipal User admin,
            @PathVariable UUID userId,
            @Valid @RequestBody(required = false) AdminActionRequest request
    ) {
        String reason = request == null ? null : request.reason();
        return adminService.suspendUser(admin.getId(), userId, reason);
    }

    @PostMapping("/{userId}/reactivate")
    public UserResponse reactivateUser(
            @AuthenticationPrincipal User admin,
            @PathVariable UUID userId
    ) {
        return adminService.reactivateUser(admin.getId(), userId);
    }
}
