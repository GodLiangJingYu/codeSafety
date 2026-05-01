package com.backend.ljy.service.impl;

import com.backend.ljy.entity.DetectionHistory;
import com.backend.ljy.repository.DetectionHistoryRepository;
import com.backend.ljy.service.HistoryService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementation of HistoryService for managing detection history records.
 */
@Service
@Transactional(readOnly = true)
public class HistoryServiceImpl implements HistoryService {

    private final DetectionHistoryRepository historyRepository;

    public HistoryServiceImpl(DetectionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Override
    public Page<DetectionHistory> getHistory(int page, int size) {
        // Default sorting: most recent first
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("detectTime").descending());
        return historyRepository.findAll(pageRequest);
    }

    @Override
    public DetectionHistory getHistoryById(Long id) {
        return historyRepository.findById(id).orElse(null);
    }
}
