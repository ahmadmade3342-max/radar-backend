package com.campus.radar.slot.controller;

import com.campus.radar.slot.dto.CampusLocationResponse;
import com.campus.radar.slot.dto.SlotRequest;
import com.campus.radar.slot.dto.SlotResponse;
import com.campus.radar.slot.service.CampusLocationService;
import com.campus.radar.slot.service.StudySlotService;
import com.campus.radar.user.modele.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class StudySlotController {

    private final StudySlotService slotService;
    private final CampusLocationService locationService;

    @GetMapping("/api/slots")
    public List<SlotResponse> visibleSlots(@AuthenticationPrincipal User viewer) {
        return slotService.findVisible(viewer);
    }

    @GetMapping("/api/slots/{slotId}")
    public SlotResponse visibleSlot(
            @PathVariable UUID slotId,
            @AuthenticationPrincipal User viewer
    ) {
        return slotService.findVisibleById(slotId, viewer);
    }

    @PostMapping("/api/slots")
    @ResponseStatus(HttpStatus.CREATED)
    public SlotResponse create(
            @AuthenticationPrincipal User author,
            @Valid @RequestBody SlotRequest request
    ) {
        return slotService.create(author, request);
    }

    @PutMapping("/api/slots/{slotId}")
    public SlotResponse update(
            @AuthenticationPrincipal User author,
            @PathVariable UUID slotId,
            @Valid @RequestBody SlotRequest request
    ) {
        return slotService.update(author, slotId, request);
    }

    @DeleteMapping("/api/slots/{slotId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(
            @AuthenticationPrincipal User author,
            @PathVariable UUID slotId
    ) {
        slotService.cancel(author, slotId);
    }

    @GetMapping("/api/locations")
    public List<CampusLocationResponse> locations() {
        return locationService.findAll().stream()
                .map(CampusLocationResponse::from)
                .toList();
    }
}
