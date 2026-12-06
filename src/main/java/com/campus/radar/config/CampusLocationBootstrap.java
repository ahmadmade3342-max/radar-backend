package com.campus.radar.config;

import com.campus.radar.slot.modele.CampusLocation;
import com.campus.radar.slot.repository.CampusLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class CampusLocationBootstrap implements ApplicationRunner {

    private final CampusLocationRepository locationRepository;

    @Override
    public void run(ApplicationArguments args) {
        Set<String> seededNames = Set.of("Bibliothèque", "Cafétéria", "Salle B12");
        Set<String> existingNames = locationRepository.findAll().stream()
                .map(CampusLocation::getName)
                .collect(java.util.stream.Collectors.toSet());

        for (String name : seededNames) {
            if (!existingNames.contains(name)) {
                CampusLocation location = new CampusLocation();
                location.setName(name);
                locationRepository.save(location);
            }
        }
    }
}
