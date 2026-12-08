package com.campus.radar.slot.repository;

import com.campus.radar.slot.modele.StudySlot;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudySlotRepository extends JpaRepository<StudySlot, UUID> {

    @Query("select s from StudySlot s join fetch s.author join fetch s.location " +
            "where s.endTime > :now and s.removedByAdmin = false and s.cancelledAt is null")
    List<StudySlot> findVisibleCandidates(@Param("now") Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StudySlot s join fetch s.author where s.id = :id")
    Optional<StudySlot> findByIdForUpdate(@Param("id") UUID id);
}
