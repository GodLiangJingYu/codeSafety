package com.backend.ljy.service;

import com.backend.ljy.entity.DetectionHistory;
import org.springframework.data.domain.Page;

/**
 * Service interface for detection history management.
 */
public interface HistoryService {

    /**
     * Get paginated detection history.
     *
     * @param page Page number (0-indexed)
     * @param size Page size
     * @return Page of detection history records
     */
    Page<DetectionHistory> getHistory(int page, int size);

    /**
     * Get a single detection history record by ID.
     *
     * @param id The record ID
     * @return The detection history record, or null if not found
     */
    DetectionHistory getHistoryById(Long id);
}
