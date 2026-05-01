package com.backend.ljy.repository;

import com.backend.ljy.entity.DetectionHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for DetectionHistory entity.
 */
@Repository
public interface DetectionHistoryRepository extends JpaRepository<DetectionHistory, Long> {
}
