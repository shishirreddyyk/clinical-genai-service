package com.shishir.clinicalgenai;

import com.shishir.clinicalgenai.service.GenAiResult;
import com.shishir.clinicalgenai.service.StubGenAiClient;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StubGenAiClientTest {

    private final StubGenAiClient client = new StubGenAiClient();

    @Test
    void extractsChiefComplaintFromFirstSentence() {
        GenAiResult r = client.structure(
                "Patient reports chest pain. BP elevated at 150/95. Prior MI in 2019.");
        assertThat(r.chiefComplaint()).contains("chest pain");
        assertThat(r.keyFindings()).isNotEmpty();
        assertThat(r.model()).isEqualTo("stub-deterministic-v1");
    }

    @Test
    void detectsExplicitFollowUp() {
        GenAiResult r = client.structure(
                "Mild cough. Schedule follow up in two weeks.");
        assertThat(r.suggestedFollowUp()).containsIgnoringCase("follow-up");
    }

    @Test
    void handlesEmptyNoteGracefully() {
        GenAiResult r = client.structure("   ");
        assertThat(r.chiefComplaint()).isEqualTo("Not stated");
        assertThat(r.keyFindings()).isNotEmpty();
    }

    @Test
    void capsKeyFindingsAtFive() {
        GenAiResult r = client.structure(
                "A. B. C. D. E. F. G. H.");
        assertThat(r.keyFindings()).hasSizeLessThanOrEqualTo(5);
    }
}
