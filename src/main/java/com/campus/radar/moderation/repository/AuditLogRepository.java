package com.campus.radar.moderation.repository;

import com.campus.radar.moderation.modele.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    java.util.List<AuditLog> findTop100ByOrderByCreatedAtDesc();
}
