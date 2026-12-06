package com.campus.radar.joinrequest.repository;

import com.campus.radar.joinrequest.modele.JoinRequest;
import com.campus.radar.joinrequest.modele.JoinRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, UUID> {

    Optional<JoinRequest> findBySlotIdAndStudentId(UUID slotId, UUID studentId);

    List<JoinRequest> findBySlotIdOrderByCreatedAtAsc(UUID slotId);

    long countBySlotIdAndStatus(UUID slotId, JoinRequestStatus status);

    @Query("select r from JoinRequest r where " +
            "(r.student.id = :firstId and r.slot.author.id = :secondId) or " +
            "(r.student.id = :secondId and r.slot.author.id = :firstId)")
    List<JoinRequest> findBetweenUsers(
            @Param("firstId") UUID firstId,
            @Param("secondId") UUID secondId
    );
}
