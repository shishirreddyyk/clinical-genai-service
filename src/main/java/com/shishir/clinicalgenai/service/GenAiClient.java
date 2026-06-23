package com.shishir.clinicalgenai.service;

/**
 * Abstraction over a GenAI provider. Implementations integrate a specific
 * cloud AI service (e.g. an LLM Messages API) or run offline for tests.
 *
 * <p>This is the same provider-abstraction pattern used in DocPilot (Python):
 * the rest of the application depends only on this interface, so the backing
 * model can be swapped via configuration without touching business logic.
 */
public interface GenAiClient {

    /**
     * Structure a free-text clinical note into discrete fields.
     *
     * @param note synthetic, non-PHI clinical text
     * @return structured result with the model identifier used
     */
    GenAiResult structure(String note);

    /**
     * @return identifier of the backing model, surfaced in responses and logs
     */
    String modelName();
}
