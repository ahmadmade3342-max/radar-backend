package com.campus.radar.admin.service;

import com.campus.radar.auth.service.AuthService;
import com.campus.radar.moderation.dto.ReportResponse;
import com.campus.radar.moderation.dto.ResolveReportRequest;
import com.campus.radar.moderation.dto.AuditLogResponse;
import com.campus.radar.moderation.modele.AuditLog;
import com.campus.radar.moderation.modele.Report;
import com.campus.radar.moderation.modele.ReportDecision;
import com.campus.radar.moderation.modele.ReportStatus;
import com.campus.radar.moderation.repository.AuditLogRepository;
import com.campus.radar.moderation.repository.ReportRepository;
import com.campus.radar.joinrequest.modele.JoinRequest;
import com.campus.radar.joinrequest.modele.JoinRequestStatus;
import com.campus.radar.joinrequest.repository.JoinRequestRepository;
import com.campus.radar.slot.modele.StudySlot;
import com.campus.radar.slot.repository.StudySlotRepository;
import com.campus.radar.user.dto.UserResponse;
import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.Role;
import com.campus.radar.user.modele.User;
import com.campus.radar.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserService userService;
    private final AuthService authService;
    private final AuditLogRepository auditLogRepository;
    private final ReportRepository reportRepository;
    private final StudySlotRepository slotRepository;
    private final JoinRequestRepository joinRequestRepository;

    @Transactional(readOnly = true)
    public List<UserResponse> findPendingUsers() {
        return userService.findByStatus(AccountStatus.PENDING)
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse approveUser(UUID adminId, UUID userId) {
        User admin = requireAdmin(adminId);
        User user = findTarget(userId);
        requireStudentInStatus(user, AccountStatus.PENDING);

        user.setStatus(AccountStatus.APPROVED);
        user.setRejectionReason(null);
        userService.save(user);
        authService.sendActivationCode(userId);
        writeAudit(admin, "APPROVE_USER", user, "Compte approuvé et code d'activation envoyé.");
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse rejectUser(UUID adminId, UUID userId, String reason) {
        User admin = requireAdmin(adminId);
        User user = findTarget(userId);
        requireStudentInStatus(user, AccountStatus.PENDING);

        user.setStatus(AccountStatus.REJECTED);
        user.setRejectionReason(reason.trim());
        userService.save(user);
        writeAudit(admin, "REJECT_USER", user, reason.trim());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse suspendUser(UUID adminId, UUID userId, String reason) {
        User admin = requireAdmin(adminId);
        User user = findTarget(userId);
        requireStudentInStatus(user, AccountStatus.ACTIVE);

        user.setStatus(AccountStatus.SUSPENDED);
        user.setTokenVersion(user.getTokenVersion() + 1);
        userService.save(user);
        writeAudit(admin, "SUSPEND_USER", user, reason == null ? "" : reason.trim());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse reactivateUser(UUID adminId, UUID userId) {
        User admin = requireAdmin(adminId);
        User user = findTarget(userId);
        requireStudentInStatus(user, AccountStatus.SUSPENDED);

        user.setStatus(AccountStatus.ACTIVE);
        user.setTokenVersion(user.getTokenVersion() + 1);
        user.setRejectionReason(null);
        userService.save(user);
        writeAudit(admin, "REACTIVATE_USER", user, "Compte réactivé.");
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public List<ReportResponse> findOpenReports(UUID adminId) {
        requireAdmin(adminId);
        return reportRepository.findByStatusOrderByCreatedAtAsc(ReportStatus.OPEN)
                .stream()
                .map(ReportResponse::from)
                .toList();
    }

    @Transactional
    public ReportResponse resolveReport(
            UUID adminId,
            UUID reportId,
            ResolveReportRequest request
    ) {
        User admin = requireAdmin(adminId);
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Signalement introuvable."));
        if (report.getStatus() != ReportStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce signalement a déjà été traité.");
        }

        if (request.decision() == ReportDecision.SLOT_REMOVED) {
            StudySlot slot = report.getTargetSlot();
            if (slot == null) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ce signalement ne cible pas un créneau.");
            }
            slot.setRemovedByAdmin(true);
            slotRepository.save(slot);
            cancelOpenJoinRequests(slot);
        } else if (request.decision() == ReportDecision.USER_SUSPENDED) {
            User target = report.getTargetUser();
            if (target.getRole() != Role.STUDENT || target.getStatus() != AccountStatus.ACTIVE) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "La cible n'est pas un étudiant actif.");
            }
            target.setStatus(AccountStatus.SUSPENDED);
            target.setTokenVersion(target.getTokenVersion() + 1);
            userService.save(target);
        }

        report.setStatus(ReportStatus.RESOLVED);
        report.setDecision(request.decision());
        report.setHandledBy(admin);
        report.setHandledAt(java.time.Instant.now());
        reportRepository.save(report);

        String details = "reportId=" + reportId + "; decision=" + request.decision()
                + (request.details() == null || request.details().isBlank()
                ? "" : "; " + request.details().trim());
        writeAudit(admin, "RESOLVE_REPORT", report.getTargetUser(), details);
        return ReportResponse.from(report);
    }

    private User requireAdmin(UUID adminId) {
        User admin = findTarget(adminId);
        if (admin.getRole() != Role.ADMIN || admin.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Accès réservé aux admins actifs.");
        }
        return admin;
    }

    private User findTarget(UUID userId) {
        return userService.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable."
                ));
    }

    private void requireStudentInStatus(User user, AccountStatus expectedStatus) {
        if (user.getRole() != Role.STUDENT || user.getStatus() != expectedStatus) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Le compte n'est pas dans l'état attendu."
            );
        }
    }

    private void writeAudit(User admin, String action, User target, String details) {
        AuditLog entry = new AuditLog();
        entry.setAdmin(admin);
        entry.setAction(action);
        entry.setTargetUser(target);
        entry.setDetails(details);
        auditLogRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<AuditLogResponse> findRecentAuditLogs(UUID adminId) {
        requireAdmin(adminId);
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc().stream()
                .map(AuditLogResponse::from)
                .toList();
    }

    private void cancelOpenJoinRequests(StudySlot slot) {
        for (JoinRequest request : joinRequestRepository
                .findBySlotIdOrderByCreatedAtAsc(slot.getId())) {
            if (request.getStatus() == JoinRequestStatus.PENDING
                    || request.getStatus() == JoinRequestStatus.ACCEPTED) {
                request.setStatus(JoinRequestStatus.CANCELLED);
                request.setDecidedAt(java.time.Instant.now());
                joinRequestRepository.save(request);
            }
        }
    }
}
