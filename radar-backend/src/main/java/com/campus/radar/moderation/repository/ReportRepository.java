package com.campus.radar.moderation.repository;

import com.campus.radar.moderation.modele.Report;
import com.campus.radar.moderation.modele.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportRepository extends JpaRepository<Report, UUID> {

    boolean existsByReporterIdAndTargetUserIdAndStatus(
            UUID reporterId,
            UUID targetUserId,
            ReportStatus status
    );

    List<Report> findByStatusOrderByCreatedAtAsc(ReportStatus status);
}
