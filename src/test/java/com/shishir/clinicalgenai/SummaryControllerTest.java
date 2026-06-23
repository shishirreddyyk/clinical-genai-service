package com.shishir.clinicalgenai;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void validNoteReturns200WithStructuredFields() throws Exception {
        String body = "{\"note\":\"Patient reports headache. Temp 38.1 C. Hydration advised.\"}";
        mockMvc.perform(post("/api/v1/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.chiefComplaint").exists())
                .andExpect(jsonPath("$.keyFindings").isArray())
                .andExpect(jsonPath("$.suggestedFollowUp").exists())
                .andExpect(jsonPath("$.model").exists());
    }

    @Test
    void blankNoteReturns400() throws Exception {
        String body = "{\"note\":\"\"}";
        mockMvc.perform(post("/api/v1/summarize")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }
}
