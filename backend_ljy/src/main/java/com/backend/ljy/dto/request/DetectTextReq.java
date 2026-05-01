package com.backend.ljy.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for text-based code detection.
 *
 * @param code     The code snippet to analyze (required)
 * @param fileName Optional file name for context
 * @param language Optional programming language hint
 */
public record DetectTextReq(
        @NotBlank(message = "Code cannot be blank")
        String code,
        String fileName,
        String language
) {
}
