package com.campus.radar.slot.repository;

import com.campus.radar.slot.modele.CampusLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CampusLocationRepository extends JpaRepository<CampusLocation, UUID> {
}
