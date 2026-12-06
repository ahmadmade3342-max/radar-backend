package com.campus.radar.moderation.repository;

import com.campus.radar.moderation.modele.Block;
import com.campus.radar.moderation.modele.BlockId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BlockRepository extends JpaRepository<Block, BlockId> {

    boolean existsByIdBlockerIdAndIdBlockedId(UUID blockerId, UUID blockedId);

    List<Block> findByBlockerIdOrBlockedId(UUID blockerId, UUID blockedId);
}
