package com.shishir.clinicalgenai.service;

import java.util.List;

/**
 * Provider-agnostic structured result returned by any {@link GenAiClient}.
 * The service layer wraps this with timing and model metadata before
 * returning it to the controller, so swapping providers never changes
 * the controller or the public API contract.
 */
public record GenAiResult(
        String chiefComplaint,
        List<String> keyFindings,
        String suggestedFollowUp,
        String model
) {
}
