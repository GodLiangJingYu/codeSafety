package com.backend.ljy.controller;

import com.backend.ljy.config.ModelApiProperties;
import com.backend.ljy.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for system status endpoints.
 */
@Tag(name = "系统模块", description = "系统健康检查和模型状态接口")
@RestController
public class SystemController {

    private final RestTemplate restTemplate;
    private final ModelApiProperties modelApiProperties;

    public SystemController(RestTemplate modelApiRestTemplate, ModelApiProperties modelApiProperties) {
        this.restTemplate = modelApiRestTemplate;
        this.modelApiProperties = modelApiProperties;
    }

    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    @GetMapping("/health")
    public Result<String> health() {
        return Result.success("UP");
    }

    @Operation(summary = "模型状态", description = "获取当前模型的运行状态")
    @GetMapping("/model/status")
    public Result<Map<String, String>> modelStatus() {
        String healthUrl = UriComponentsBuilder
                .fromUriString(modelApiProperties.baseUrl())
                .path(modelApiProperties.healthPath())
                .build()
                .toUriString();

        Map<String, String> modelState = new HashMap<>();
        modelState.put("model", "gnn-vuln-detector");
        modelState.put("mode", "python-api");
        modelState.put("healthUrl", healthUrl);

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(healthUrl, Map.class);
            Map body = response.getBody();
            String status = body != null && body.get("status") != null ? String.valueOf(body.get("status")) : "unknown";
            modelState.put("status", status);
            modelState.put("version", body != null && body.get("version") != null ? String.valueOf(body.get("version")) : "unknown");
            modelState.put("device", body != null && body.get("device") != null ? String.valueOf(body.get("device")) : "unknown");
        } catch (Exception e) {
            modelState.put("status", "down");
            modelState.put("version", "unknown");
            modelState.put("device", "unknown");
        }

        return Result.success(modelState);
    }
}
