package com.campus.radar.moderation.controller;

import com.campus.radar.moderation.dto.CreateReportRequest;
import com.campus.radar.moderation.dto.ReportResponse;
import com.campus.radar.moderation.service.ModerationService;
import com.campus.radar.user.modele.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ModerationController {

    private final ModerationService moderationService;

    @PostMapping("/blocks/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void block(
            @AuthenticationPrincipal User blocker,
            @PathVariable UUID userId
    ) {
        moderationService.block(blocker, userId);
    }

    @DeleteMapping("/blocks/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblock(
            @AuthenticationPrincipal User blocker,
            @PathVariable UUID userId
    ) {
        moderationService.unblock(blocker, userId);
    }

    @PostMapping("/reports")
    @ResponseStatus(HttpStatus.CREATED)
    public ReportResponse report(
            @AuthenticationPrincipal User reporter,
            @Valid @RequestBody CreateReportRequest request
    ) {
        return moderationService.report(reporter, request);
    }
}
