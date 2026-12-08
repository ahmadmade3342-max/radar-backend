package com.campus.radar.joinrequest.service;

import com.campus.radar.joinrequest.dto.JoinDecisionRequest;
import com.campus.radar.joinrequest.dto.JoinRequestResponse;
import com.campus.radar.joinrequest.modele.JoinRequest;
import com.campus.radar.joinrequest.modele.JoinRequestStatus;
import com.campus.radar.joinrequest.repository.JoinRequestRepository;
import com.campus.radar.moderation.repository.BlockRepository;
import com.campus.radar.slot.modele.StudySlot;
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
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JoinRequestService {

    private final JoinRequestRepository requestRepository;
    private final StudySlotRepository slotRepository;
    private final BlockRepository blockRepository;

    @Transactional
    public JoinRequestResponse requestToJoin(UUID slotId, User student) {
        requireActiveStudent(student);
        StudySlot slot = findSlot(slotId);
        requireJoinable(slot);

        if (slot.getAuthor().getId().equals(student.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Tu ne peux pas rejoindre ton propre créneau.");
        }
        if (isBlockedEitherWay(student.getId(), slot.getAuthor().getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Créneau introuvable.");
        }

        JoinRequest request = requestRepository
                .findBySlotIdAndStudentId(slotId, student.getId())
                .orElse(null);
        if (request == null) {
            request = new JoinRequest();
            request.setSlot(slot);
            request.setStudent(student);
        } else if (request.getStatus() != JoinRequestStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Une demande existe déjà pour ce créneau.");
        }

        request.setStatus(JoinRequestStatus.PENDING);
        request.setDecidedAt(null);
        return JoinRequestResponse.from(requestRepository.save(request));
    }

    @Transactional
    public void cancel(UUID requestId, User student) {
        requireActiveStudent(student);
        JoinRequest request = findRequest(requestId);
        if (!request.getStudent().getId().equals(student.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Tu ne peux annuler que ta propre demande.");
        }
        if (request.getStatus() != JoinRequestStatus.PENDING
                && request.getStatus() != JoinRequestStatus.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cette demande ne peut plus être annulée.");
        }
        request.setStatus(JoinRequestStatus.CANCELLED);
        request.setDecidedAt(Instant.now());
        requestRepository.save(request);
    }

    @Transactional(readOnly = true)
    public List<JoinRequestResponse> findForSlot(UUID slotId, User author) {
        requireActiveStudent(author);
        StudySlot slot = findSlot(slotId);
        requireOwner(author, slot);
        return requestRepository.findBySlotIdOrderByCreatedAtAsc(slotId).stream()
                .map(JoinRequestResponse::from)
                .toList();
    }

    @Transactional
    public JoinRequestResponse decide(
            UUID requestId,
            User author,
            JoinDecisionRequest.Decision decision
    ) {
        requireActiveStudent(author);
        JoinRequest request = findRequest(requestId);
        StudySlot slot = slotRepository.findByIdForUpdate(request.getSlot().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Créneau introuvable."));
        requireOwner(author, slot);
        requireJoinable(slot);
        if (request.getStatus() != JoinRequestStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Seules les demandes en attente peuvent être traitées.");
        }

        if (decision == JoinDecisionRequest.Decision.ACCEPT) {
            long accepted = requestRepository.countBySlotIdAndStatus(
                    slot.getId(), JoinRequestStatus.ACCEPTED);
            if (accepted >= slot.getMaxParticipants()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Ce créneau n'a plus de place.");
            }
            request.setStatus(JoinRequestStatus.ACCEPTED);
        } else {
            request.setStatus(JoinRequestStatus.DECLINED);
        }
        request.setDecidedAt(Instant.now());
        return JoinRequestResponse.from(requestRepository.save(request));
    }

    private StudySlot findSlot(UUID slotId) {
        return slotRepository.findById(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Créneau introuvable."));
    }

    private JoinRequest findRequest(UUID requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Demande introuvable."));
    }

    private void requireJoinable(StudySlot slot) {
        if (slot.isRemovedByAdmin() || slot.getCancelledAt() != null
                || !slot.getEndTime().isAfter(Instant.now())
                || slot.getAuthor().getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce créneau n'accepte plus de demandes.");
        }
    }

    private void requireOwner(User user, StudySlot slot) {
        if (!slot.getAuthor().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Seul le créateur du créneau peut traiter ses demandes.");
        }
    }

    private void requireActiveStudent(User user) {
        if (user.getRole() != Role.STUDENT || user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cette action est réservée aux étudiants actifs.");
        }
    }

    private boolean isBlockedEitherWay(UUID firstId, UUID secondId) {
        return blockRepository.existsByIdBlockerIdAndIdBlockedId(firstId, secondId)
                || blockRepository.existsByIdBlockerIdAndIdBlockedId(secondId, firstId);
    }
}
