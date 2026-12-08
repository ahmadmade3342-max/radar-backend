package com.campus.radar.joinrequest.controller;

import com.campus.radar.joinrequest.dto.JoinDecisionRequest;
import com.campus.radar.joinrequest.dto.JoinRequestResponse;
import com.campus.radar.joinrequest.service.JoinRequestService;
import com.campus.radar.user.modele.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class JoinRequestController {

    private final JoinRequestService joinRequestService;

    @PostMapping("/slots/{slotId}/join-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public JoinRequestResponse requestToJoin(
            @PathVariable UUID slotId,
            @AuthenticationPrincipal User student
    ) {
        return joinRequestService.requestToJoin(slotId, student);
    }

    @GetMapping("/slots/{slotId}/join-requests")
    public List<JoinRequestResponse> findForSlot(
            @PathVariable UUID slotId,
            @AuthenticationPrincipal User author
    ) {
        return joinRequestService.findForSlot(slotId, author);
    }

    @DeleteMapping("/join-requests/{requestId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal User student
    ) {
        joinRequestService.cancel(requestId, student);
    }

    @PostMapping("/join-requests/{requestId}/decision")
    public JoinRequestResponse decide(
            @PathVariable UUID requestId,
            @AuthenticationPrincipal User author,
            @Valid @RequestBody JoinDecisionRequest request
    ) {
        return joinRequestService.decide(requestId, author, request.decision());
    }
}
