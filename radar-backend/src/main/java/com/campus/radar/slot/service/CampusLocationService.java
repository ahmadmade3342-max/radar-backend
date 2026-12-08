package com.campus.radar.slot.service;

import com.campus.radar.slot.modele.CampusLocation;
import com.campus.radar.slot.repository.CampusLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampusLocationService {

    private final CampusLocationRepository locationRepository;

    @Transactional(readOnly = true)
    public List<CampusLocation> findAll() {
        return locationRepository.findAll();
    }
}
