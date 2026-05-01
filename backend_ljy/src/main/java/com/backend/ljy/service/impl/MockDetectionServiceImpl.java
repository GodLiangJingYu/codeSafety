package com.backend.ljy.service.impl;

import com.backend.ljy.dto.request.DetectTextReq;
import com.backend.ljy.dto.response.DetectRes;
import com.backend.ljy.entity.DetectionHistory;
import com.backend.ljy.repository.DetectionHistoryRepository;
import com.backend.ljy.service.DetectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Mock implementation of DetectionService.
 * Returns fixed mock data to simulate vulnerability detection for frontend development.
 */
 //@Service  // Disabled: replaced by ApiDetectionServiceImpl
@Transactional
public class MockDetectionServiceImpl implements DetectionService {

    private final DetectionHistoryRepository historyRepository;

    public MockDetectionServiceImpl(DetectionHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    @Override
    public DetectRes detect(DetectTextReq req) {
        // Simulate processing delay (500ms)
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // Generate mock detection result
        DetectRes result = generateMockResult(req.code());

        // Save to history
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

        // Reuse detect logic
        DetectTextReq req = new DetectTextReq(content, fileName, detectLanguage(fileName));
        return detect(req);
    }

    /**
     * Generate mock detection result based on code hash for variability.
     */
    private DetectRes generateMockResult(String code) {
        // Use code hash to generate pseudo-random but deterministic results
        int hash = Math.abs(code.hashCode()) % 3;

        return switch (hash) {
            case 0 -> new DetectRes(
                    "safe",
                    0.98,
                    null,
                    null,
                    "No vulnerabilities detected. Code appears to be secure."
            );
            case 1 -> new DetectRes(
                    "vulnerable",
                    0.95,
                    "SQL Injection",
                    "Line 4: execute(sql)",
                    "Detected unsanitized input in SQL query. User input is directly concatenated into SQL statement without proper escaping or parameterization."
            );
            default -> new DetectRes(
                    "vulnerable",
                    0.87,
                    "Cross-Site Scripting (XSS)",
                    "Line 12: innerHTML = userInput",
                    "Detected potential XSS vulnerability. User-controlled data is assigned to innerHTML without sanitization."
            );
        };
    }

    /**
     * Save detection result to history.
     */
    private void saveHistory(String fileName, String fileContent, DetectRes result) {
        DetectionHistory history = new DetectionHistory();
        history.setFileName(fileName != null ? fileName : "unnamed");
        history.setFileContent(fileContent);
        history.setVerdict(result.verdict());
        history.setConfidence(result.confidence());
        history.setVulnerabilityType(result.vulnerabilityType());
        history.setEvidence(result.evidence());
        history.setExplanation(result.explanation());
        // detectTime is set automatically by @PrePersist

        historyRepository.save(history);
    }

    /**
     * Detect programming language from file extension.
     */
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
