package com.campus.radar.admin.controller;

import com.campus.radar.admin.service.AdminService;
import com.campus.radar.moderation.dto.AuditLogResponse;
import com.campus.radar.user.modele.User;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/audit-logs")
@RequiredArgsConstructor
public class AdminAuditController {

    private final AdminService adminService;

    @GetMapping
    public List<AuditLogResponse> recentLogs(@AuthenticationPrincipal User admin) {
        return adminService.findRecentAuditLogs(admin.getId());
    }
}
