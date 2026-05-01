package com.backend.ljy.dto.response;

/**
 * Response DTO for vulnerability detection results.
 *
 * @param verdict           Detection verdict: "safe", "vulnerable", or "unknown"
 * @param confidence        Confidence score (0.0 - 1.0)
 * @param vulnerabilityType Type of vulnerability detected (if any)
 * @param evidence          Code evidence (line numbers, snippets)
 * @param explanation       Human-readable explanation of the finding
 */
public record DetectRes(
        String verdict,
        Double confidence,
        String vulnerabilityType,
        String evidence,
        String explanation
) {
}
