package com.shishir.clinicalgenai.controller;

import com.shishir.clinicalgenai.dto.SummarizeRequest;
import com.shishir.clinicalgenai.dto.SummarizeResponse;
import com.shishir.clinicalgenai.service.SummarizationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public API for structuring clinical notes via the integrated GenAI model.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Summarization", description = "Structure clinical notes with GenAI")
public class SummaryController {

    private final SummarizationService service;

    public SummaryController(SummarizationService service) {
        this.service = service;
    }

    @Operation(summary = "Structure a clinical note into discrete fields")
    @PostMapping(
            value = "/summarize",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public SummarizeResponse summarize(@Valid @RequestBody SummarizeRequest request) {
        return service.summarize(request.note());
    }
}
