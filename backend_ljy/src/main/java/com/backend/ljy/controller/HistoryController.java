package com.backend.ljy.controller;

import com.backend.ljy.common.result.Result;
import com.backend.ljy.entity.DetectionHistory;
import com.backend.ljy.service.HistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for detection history management.
 */
@Tag(name = "历史记录模块", description = "检测历史记录相关接口")
@RestController
@RequestMapping("/history")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @Operation(summary = "获取检测历史列表", description = "分页获取检测历史记录")
    @GetMapping
    public Result<Page<DetectionHistory>> getHistory(
            @Parameter(description = "页码 (从0开始)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页数量")
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<DetectionHistory> history = historyService.getHistory(page, size);
        return Result.success(history);
    }

    @Operation(summary = "获取单条检测记录", description = "根据ID获取检测历史详情")
    @GetMapping("/{id}")
    public Result<DetectionHistory> getHistoryById(
            @Parameter(description = "记录ID")
            @PathVariable Long id
    ) {
        DetectionHistory history = historyService.getHistoryById(id);
        if (history == null) {
            return Result.error(404, "Record not found");
        }
        return Result.success(history);
    }
}
