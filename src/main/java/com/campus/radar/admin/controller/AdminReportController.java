package com.campus.radar.admin.controller;

import com.campus.radar.admin.service.AdminService;
import com.campus.radar.moderation.dto.ReportResponse;
import com.campus.radar.moderation.dto.ResolveReportRequest;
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
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
public class AdminReportController {

    private final AdminService adminService;

    @GetMapping("/open")
    public List<ReportResponse> openReports(@AuthenticationPrincipal User admin) {
        return adminService.findOpenReports(admin.getId());
    }

    @PostMapping("/{reportId}/resolve")
    public ReportResponse resolve(
            @AuthenticationPrincipal User admin,
            @PathVariable UUID reportId,
            @Valid @RequestBody ResolveReportRequest request
    ) {
        return adminService.resolveReport(admin.getId(), reportId, request);
    }
}
