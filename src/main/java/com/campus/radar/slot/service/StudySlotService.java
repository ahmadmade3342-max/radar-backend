package com.campus.radar.slot.service;

import com.campus.radar.joinrequest.modele.JoinRequestStatus;
import com.campus.radar.joinrequest.repository.JoinRequestRepository;
import com.campus.radar.moderation.modele.Block;
import com.campus.radar.moderation.repository.BlockRepository;
import com.campus.radar.slot.dto.SlotRequest;
import com.campus.radar.slot.dto.SlotResponse;
import com.campus.radar.slot.modele.CampusLocation;
import com.campus.radar.slot.modele.StudySlot;
import com.campus.radar.slot.repository.CampusLocationRepository;
import com.campus.radar.slot.repository.StudySlotRepository;
import com.campus.radar.user.modele.AccountStatus;
import com.campus.radar.user.modele.Role;
import com.campus.radar.user.modele.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudySlotService {

    private final StudySlotRepository slotRepository;
    private final CampusLocationRepository locationRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final BlockRepository blockRepository;

    @Transactional(readOnly = true)
    public List<SlotResponse> findVisible(User viewer) {
        requireActiveStudent(viewer);
        Set<UUID> blockedUsers = blockedUserIds(viewer.getId());

        return slotRepository.findVisibleCandidates(Instant.now()).stream()
                .filter(slot -> slot.getAuthor().getStatus() == AccountStatus.ACTIVE)
                .filter(slot -> !blockedUsers.contains(slot.getAuthor().getId()))
                .map(slot -> {
                    boolean privateDetails = hasPrivateAccess(viewer, slot);
                    long accepted = joinRequestRepository.countBySlotIdAndStatus(
                            slot.getId(), JoinRequestStatus.ACCEPTED);
                    return SlotResponse.from(
                            slot,
                            Math.max(0, slot.getMaxParticipants() - accepted),
                            privateDetails
                    );
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public SlotResponse findVisibleById(UUID slotId, User viewer) {
        requireActiveStudent(viewer);
        StudySlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Créneau introuvable."));

        boolean visible = slot.getEndTime().isAfter(Instant.now())
                && !slot.isRemovedByAdmin()
                && slot.getCancelledAt() == null
                && slot.getAuthor().getStatus() == AccountStatus.ACTIVE
                && !isBlockedEitherWay(viewer.getId(), slot.getAuthor().getId());

        if (!visible) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Créneau introuvable.");
        }

        long accepted = joinRequestRepository.countBySlotIdAndStatus(
                slotId, JoinRequestStatus.ACCEPTED);
        return SlotResponse.from(
                slot,
                Math.max(0, slot.getMaxParticipants() - accepted),
                hasPrivateAccess(viewer, slot)
        );
    }

    @Transactional
    public SlotResponse create(User author, SlotRequest request) {
        requireActiveStudent(author);
        validateTime(request);
        CampusLocation location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lieu introuvable."));

        StudySlot slot = new StudySlot();
        slot.setAuthor(author);
        apply(slot, request, location);
        slotRepository.save(slot);
        return SlotResponse.from(slot, slot.getMaxParticipants(), true);
    }

    @Transactional
    public SlotResponse update(User author, UUID slotId, SlotRequest request) {
        requireActiveStudent(author);
        validateTime(request);
        StudySlot slot = findSlotForUpdate(slotId);
        requireOwner(author, slot);
        if (slot.isRemovedByAdmin() || slot.getCancelledAt() != null
                || !slot.getEndTime().isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce créneau ne peut plus être modifié.");
        }
        CampusLocation location = locationRepository.findById(request.locationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lieu introuvable."));

        long accepted = joinRequestRepository.countBySlotIdAndStatus(
                slotId, JoinRequestStatus.ACCEPTED);
        if (request.maxParticipants() < accepted) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "La capacité ne peut pas être inférieure au nombre de participants acceptés.");
        }

        apply(slot, request, location);
        return SlotResponse.from(slot, request.maxParticipants() - accepted, true);
    }

    @Transactional
    public void cancel(User author, UUID slotId) {
        requireActiveStudent(author);
        StudySlot slot = findSlotForUpdate(slotId);
        requireOwner(author, slot);
        if (slot.isRemovedByAdmin() || slot.getCancelledAt() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce créneau est déjà retiré.");
        }
        slot.setCancelledAt(Instant.now());
        slotRepository.save(slot);
        for (var request : joinRequestRepository.findBySlotIdOrderByCreatedAtAsc(slotId)) {
            if (request.getStatus() == JoinRequestStatus.PENDING
                    || request.getStatus() == JoinRequestStatus.ACCEPTED) {
                request.setStatus(JoinRequestStatus.CANCELLED);
                request.setDecidedAt(Instant.now());
                joinRequestRepository.save(request);
            }
        }
    }

    private void apply(StudySlot slot, SlotRequest request, CampusLocation location) {
        slot.setSubject(request.subject().trim());
        slot.setLocation(location);
        slot.setStatus(request.status());
        slot.setStartTime(request.startTime());
        slot.setEndTime(request.endTime());
        slot.setNote(request.note() == null || request.note().isBlank()
                ? null : request.note().trim());
        slot.setMaxParticipants(request.maxParticipants());
    }

    private void validateTime(SlotRequest request) {
        if (!request.endTime().isAfter(request.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "endTime doit être après startTime.");
        }
    }

    private StudySlot findSlotForUpdate(UUID slotId) {
        return slotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Créneau introuvable."));
    }

    private void requireOwner(User user, StudySlot slot) {
        if (!slot.getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul le créateur peut modifier ce créneau.");
        }
    }

    private void requireActiveStudent(User user) {
        if (user.getRole() != Role.STUDENT || user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette action est réservée aux étudiants actifs.");
        }
    }

    private Set<UUID> blockedUserIds(UUID userId) {
        Set<UUID> result = new HashSet<>();
        for (Block block : blockRepository.findByBlockerIdOrBlockedId(userId, userId)) {
            result.add(block.getBlocker().getId().equals(userId)
                    ? block.getBlocked().getId()
                    : block.getBlocker().getId());
        }
        return result;
    }

    private boolean isBlockedEitherWay(UUID firstId, UUID secondId) {
        return blockRepository.existsByIdBlockerIdAndIdBlockedId(firstId, secondId)
                || blockRepository.existsByIdBlockerIdAndIdBlockedId(secondId, firstId);
    }

    private boolean hasPrivateAccess(User viewer, StudySlot slot) {
        if (slot.getAuthor().getId().equals(viewer.getId())) {
            return true;
        }
        return joinRequestRepository.findBySlotIdAndStudentId(
                        slot.getId(), viewer.getId())
                .map(request -> request.getStatus() == JoinRequestStatus.ACCEPTED)
                .orElse(false);
    }
}
