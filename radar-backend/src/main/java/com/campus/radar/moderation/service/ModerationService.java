package com.campus.radar.moderation.service;

import com.campus.radar.moderation.dto.CreateReportRequest;
import com.campus.radar.moderation.dto.ReportResponse;
import com.campus.radar.moderation.modele.Block;
import com.campus.radar.moderation.modele.BlockId;
import com.campus.radar.moderation.modele.Report;
import com.campus.radar.moderation.modele.ReportStatus;
import com.campus.radar.moderation.repository.BlockRepository;
import com.campus.radar.moderation.repository.ReportRepository;
import com.campus.radar.joinrequest.modele.JoinRequest;
import com.campus.radar.joinrequest.modele.JoinRequestStatus;
import com.campus.radar.joinrequest.repository.JoinRequestRepository;
import com.campus.radar.slot.modele.StudySlot;
import com.campus.radar.slot.repository.StudySlotRepository;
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
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class ModerationService {

    private final UserService userService;
    private final StudySlotRepository slotRepository;
    private final BlockRepository blockRepository;
    private final ReportRepository reportRepository;
    private final JoinRequestRepository joinRequestRepository;

    @Transactional
    public void block(User blocker, UUID blockedId) {
        requireActiveStudent(blocker);
        if (blocker.getId().equals(blockedId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tu ne peux pas bloquer ton propre compte.");
        }
        User blocked = userService.findById(blockedId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable."));

        BlockId id = new BlockId();
        id.setBlockerId(blocker.getId());
        id.setBlockedId(blocked.getId());
        if (!blockRepository.existsById(id)) {
            Block block = new Block();
            block.setId(id);
            block.setBlocker(blocker);
            block.setBlocked(blocked);
            blockRepository.save(block);
        }

        for (JoinRequest request : joinRequestRepository
                .findBetweenUsers(blocker.getId(), blocked.getId())) {
            if (request.getStatus() == JoinRequestStatus.PENDING
                    || request.getStatus() == JoinRequestStatus.ACCEPTED) {
                request.setStatus(JoinRequestStatus.CANCELLED);
                request.setDecidedAt(Instant.now());
                joinRequestRepository.save(request);
            }
        }
    }

    @Transactional
    public void unblock(User blocker, UUID blockedId) {
        requireActiveStudent(blocker);
        BlockId id = new BlockId();
        id.setBlockerId(blocker.getId());
        id.setBlockedId(blockedId);
        blockRepository.deleteById(id);
    }

    @Transactional
    public ReportResponse report(User reporter, CreateReportRequest request) {
        requireActiveStudent(reporter);
        if (request.targetUserId() == null && request.targetSlotId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Une cible utilisateur ou créneau est requise.");
        }
        if (request.targetUserId() != null && request.targetSlotId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Indique une seule cible : utilisateur ou créneau.");
        }

        User target;
        StudySlot targetSlot = null;
        if (request.targetSlotId() != null) {
            targetSlot = slotRepository.findById(request.targetSlotId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Créneau introuvable."));
            target = targetSlot.getAuthor();
        } else {
            target = userService.findById(request.targetUserId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
        }

        if (reporter.getId().equals(target.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Tu ne peux pas te signaler toi-même.");
        }
        if (reportRepository.existsByReporterIdAndTargetUserIdAndStatus(
                reporter.getId(), target.getId(), ReportStatus.OPEN)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tu as déjà un signalement ouvert contre cette cible.");
        }

        Report report = new Report();
        report.setReporter(reporter);
        report.setTargetUser(target);
        report.setTargetSlot(targetSlot);
        report.setReason(request.reason());
        report.setComment(request.comment() == null ? null : request.comment().trim());
        report.setStatus(ReportStatus.OPEN);
        return ReportResponse.from(reportRepository.save(report));
    }

    private void requireActiveStudent(User user) {
        if (user.getRole() != Role.STUDENT || user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette action est réservée aux étudiants actifs.");
        }
    }
}
