package com.shishir.clinicalgenai;

import com.shishir.clinicalgenai.dto.SummarizeResponse;
import com.shishir.clinicalgenai.service.StubGenAiClient;
import com.shishir.clinicalgenai.service.SummarizationService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SummarizationServiceTest {

    private final SummarizationService service =
            new SummarizationService(new StubGenAiClient());

    @Test
    void summarizePopulatesAllFieldsAndLatency() {
        SummarizeResponse resp = service.summarize(
                "Patient presents with shortness of breath. O2 sat 92 percent.");
        assertThat(resp.chiefComplaint()).isNotBlank();
        assertThat(resp.keyFindings()).isNotEmpty();
        assertThat(resp.suggestedFollowUp()).isNotBlank();
        assertThat(resp.model()).isNotBlank();
        assertThat(resp.latencyMs()).isGreaterThanOrEqualTo(0);
    }
}
