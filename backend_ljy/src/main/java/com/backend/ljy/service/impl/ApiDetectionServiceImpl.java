package com.backend.ljy.service.impl;

import com.backend.ljy.config.ModelApiProperties;
import com.backend.ljy.dto.request.DetectTextReq;
import com.backend.ljy.dto.response.DetectRes;
import com.backend.ljy.entity.DetectionHistory;
import com.backend.ljy.repository.DetectionHistoryRepository;
import com.backend.ljy.service.DetectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;

/**
 * Implementation of DetectionService that calls the Python AI Model API.
 */
@Service
@Transactional
public class ApiDetectionServiceImpl implements DetectionService {

    private final DetectionHistoryRepository historyRepository;
    private final RestTemplate restTemplate;
    private final ModelApiProperties modelApiProperties;

    public ApiDetectionServiceImpl(
            DetectionHistoryRepository historyRepository,
            RestTemplate modelApiRestTemplate,
            ModelApiProperties modelApiProperties
    ) {
        this.historyRepository = historyRepository;
        this.restTemplate = modelApiRestTemplate;
        this.modelApiProperties = modelApiProperties;
    }

    @Override
    public DetectRes detect(DetectTextReq req) {
        DetectRes result;
        String predictUrl = UriComponentsBuilder
                .fromUriString(modelApiProperties.baseUrl())
                .path(modelApiProperties.predictPath())
                .build()
                .toUriString();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("code", req.code());

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(predictUrl, request, Map.class);
            Map<String, Object> body = response.getBody();

            if (body != null && Boolean.TRUE.equals(body.get("is_vulnerable"))) {
                double prob = ((Number) body.get("probability")).doubleValue();
                result = new DetectRes(
                        "vulnerable",
                        prob,
                        "潜在代码漏洞", 
                        "基于模型分析",
                        "模型检测出当前代码存在漏洞风险，漏洞置信度: " + String.format("%.2f%%", prob * 100)
                );
            } else {
                double prob = body != null ? ((Number) body.get("probability")).doubleValue() : 0.0;
                result = new DetectRes(
                        "safe",
                        1.0 - prob,
                        null,
                        null,
                        "代码安全，未检测出明显漏洞。安全置信度: " + String.format("%.2f%%", (1.0 - prob) * 100)
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
            result = new DetectRes(
                    "unknown",
                    0.0,
                    "API 调用失败",
                    null,
                    "无法连接到 Python 模型 API 服务，请确认模型服务已启动并可访问: " + predictUrl
            );
        }

        saveHistory(req.fileName(), req.code(), result);
        return result;
    }

    @Override
    public DetectRes detectFile(MultipartFile file) {
        String content;
        try {
            content = new String(file.getBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read uploaded file", e);
        }

        String fileName = file.getOriginalFilename();
        DetectTextReq req = new DetectTextReq(content, fileName, detectLanguage(fileName));
        return detect(req);
    }

    private void saveHistory(String fileName, String fileContent, DetectRes result) {
        DetectionHistory history = new DetectionHistory();
        history.setFileName(fileName != null ? fileName : "unnamed");
        history.setFileContent(fileContent);
        history.setVerdict(result.verdict());
        history.setConfidence(result.confidence());
        history.setVulnerabilityType(result.vulnerabilityType());
        history.setEvidence(result.evidence());
        history.setExplanation(result.explanation());

        historyRepository.save(history);
    }

    private String detectLanguage(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "unknown";
        }
        String ext = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return switch (ext) {
            case "py" -> "Python";
            case "java" -> "Java";
            case "js" -> "JavaScript";
            case "ts" -> "TypeScript";
            case "c", "h" -> "C";
            case "cpp", "hpp" -> "C++";
            case "go" -> "Go";
            case "rs" -> "Rust";
            case "php" -> "PHP";
            case "rb" -> "Ruby";
            default -> ext;
        };
    }
}
