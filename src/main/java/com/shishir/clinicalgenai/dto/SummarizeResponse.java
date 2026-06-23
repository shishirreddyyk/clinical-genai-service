package com.shishir.clinicalgenai.dto;

import java.util.List;

/**
 * Structured output extracted from a clinical note by the GenAI provider.
 * Fields are intentionally generic so the same shape works across providers.
 */
public record SummarizeResponse(
        String chiefComplaint,
        List<String> keyFindings,
        String suggestedFollowUp,
        String model,
        long latencyMs
) {
}
