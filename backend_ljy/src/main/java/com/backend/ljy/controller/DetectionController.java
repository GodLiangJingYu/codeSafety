package com.backend.ljy.controller;

import com.backend.ljy.common.result.Result;
import com.backend.ljy.dto.request.DetectTextReq;
import com.backend.ljy.dto.response.DetectRes;
import com.backend.ljy.service.DetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * Controller for vulnerability detection endpoints.
 */
@Tag(name = "检测模块", description = "漏洞检测相关接口")
@RestController
@RequestMapping("/detect")
public class DetectionController {

    private final DetectionService detectionService;

    public DetectionController(DetectionService detectionService) {
        this.detectionService = detectionService;
    }

    @Operation(summary = "文本代码检测", description = "对提交的代码文本进行漏洞检测")
    @PostMapping
    public Result<DetectRes> detect(
            @RequestBody @Valid DetectTextReq req
    ) {
        DetectRes result = detectionService.detect(req);
        return Result.success(result);
    }

    @Operation(summary = "文件上传检测", description = "上传代码文件进行漏洞检测")
    @PostMapping("/file")
    public Result<DetectRes> detectFile(
            @Parameter(description = "待检测的代码文件")
            @RequestPart("file") MultipartFile file
    ) {
        DetectRes result = detectionService.detectFile(file);
        return Result.success(result);
    }
}
