package com.shishir.clinicalgenai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Inbound request carrying a free-text clinical note to be structured.
 * Synthetic, non-PHI text only - see README.
 */
public record SummarizeRequest(
        @NotBlank(message = "note must not be blank")
        @Size(max = 8000, message = "note must be 8000 characters or fewer")
        String note
) {
}
