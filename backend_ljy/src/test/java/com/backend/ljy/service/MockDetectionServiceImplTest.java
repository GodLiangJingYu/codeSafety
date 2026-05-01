package com.backend.ljy.service;

import com.backend.ljy.dto.request.DetectTextReq;
import com.backend.ljy.dto.response.DetectRes;
import com.backend.ljy.entity.DetectionHistory;
import com.backend.ljy.repository.DetectionHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for MockDetectionServiceImpl.
 * Uses real H2 database for testing.
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class MockDetectionServiceImplTest {

    @Autowired
    private DetectionService detectionService;

    @Autowired
    private DetectionHistoryRepository historyRepository;

    @Test
    @Order(1)
    @DisplayName("detect() should return non-null verdict and save history")
    void testDetectTextSavesHistory() {
        // Arrange
        long countBefore = historyRepository.count();
        DetectTextReq req = new DetectTextReq(
                "SELECT * FROM users WHERE id = " + "userInput",
                "test.sql",
                "SQL"
        );

        // Act
        DetectRes result = detectionService.detect(req);

        // Assert - result is valid
        assertNotNull(result, "Result should not be null");
        assertNotNull(result.verdict(), "Verdict should not be null");
        assertTrue(
                result.verdict().equals("safe") ||
                result.verdict().equals("vulnerable") ||
                result.verdict().equals("unknown"),
                "Verdict should be one of: safe, vulnerable, unknown"
        );
        assertNotNull(result.confidence(), "Confidence should not be null");
        assertTrue(result.confidence() >= 0 && result.confidence() <= 1,
                "Confidence should be between 0 and 1");

        // Assert - history is saved
        assertEquals(countBefore + 1, historyRepository.count(),
                "History count should increase by 1");

        // Verify the saved record
        DetectionHistory latest = historyRepository.findAll(Sort.by("id").descending()).get(0);
        assertEquals("test.sql", latest.getFileName());
        assertEquals(result.verdict(), latest.getVerdict());
        assertEquals(result.confidence(), latest.getConfidence());
    }

    @Test
    @Order(2)
    @DisplayName("detect() should work with minimal input (code only)")
    void testDetectWithMinimalInput() {
        // Arrange
        DetectTextReq req = new DetectTextReq("print('hello world')", null, null);

        // Act
        DetectRes result = detectionService.detect(req);

        // Assert
        assertNotNull(result.verdict());
        assertNotNull(result.confidence());
    }

    @Test
    @Order(3)
    @DisplayName("detect() should produce consistent results for same input")
    void testDetectDeterministic() {
        // Arrange
        String code = "function test() { return 42; }";
        DetectTextReq req1 = new DetectTextReq(code, "test.js", "JavaScript");
        DetectTextReq req2 = new DetectTextReq(code, "test.js", "JavaScript");

        // Act
        DetectRes result1 = detectionService.detect(req1);
        DetectRes result2 = detectionService.detect(req2);

        // Assert - same code should produce same verdict (deterministic mock)
        assertEquals(result1.verdict(), result2.verdict(),
                "Same code should produce same verdict");
        assertEquals(result1.confidence(), result2.confidence(),
                "Same code should produce same confidence");
    }
}
