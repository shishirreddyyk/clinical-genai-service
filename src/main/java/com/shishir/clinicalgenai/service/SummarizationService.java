package com.shishir.clinicalgenai.service;

import com.shishir.clinicalgenai.dto.SummarizeResponse;
import org.springframework.stereotype.Service;

/**
 * Orchestrates note structuring: delegates to whichever {@link GenAiClient}
 * is wired by the active profile, measures call latency, and assembles the
 * public response. Holds no provider-specific logic, so providers swap
 * cleanly behind the {@link GenAiClient} seam.
 */
@Service
public class SummarizationService {

    private final GenAiClient client;

    public SummarizationService(GenAiClient client) {
        this.client = client;
    }

    public SummarizeResponse summarize(String note) {
        long start = System.nanoTime();
        GenAiResult result = client.structure(note);
        long latencyMs = (System.nanoTime() - start) / 1_000_000;

        return new SummarizeResponse(
                result.chiefComplaint(),
                result.keyFindings(),
                result.suggestedFollowUp(),
                result.model(),
                latencyMs);
    }
}
