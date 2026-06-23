package com.shishir.clinicalgenai.service;

/**
 * Raised when an integrated GenAI provider call or response parse fails.
 * Translated to an HTTP 502 by the global exception handler.
 */
public class GenAiException extends RuntimeException {
    public GenAiException(String message) {
        super(message);
    }
}
