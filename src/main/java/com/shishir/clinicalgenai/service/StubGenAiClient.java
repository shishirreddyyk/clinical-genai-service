package com.shishir.clinicalgenai.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Deterministic, offline implementation used for tests, CI, and local runs
 * without an API key. It applies light heuristics to the note so the output
 * is structured and predictable rather than random, which keeps the test
 * suite hermetic and free of network calls or secrets.
 *
 * <p>Active by default and whenever the {@code stub} profile is selected.
 */
@Component
@Profile({"default", "stub", "test"})
public class StubGenAiClient implements GenAiClient {

    private static final String MODEL = "stub-deterministic-v1";

    @Override
    public GenAiResult structure(String note) {
        String trimmed = note == null ? "" : note.strip();
        String[] sentences = trimmed.isEmpty()
                ? new String[0]
                : trimmed.split("(?<=[.!?])\\s+");

        String chiefComplaint = sentences.length > 0
                ? sentences[0].strip()
                : "Not stated";

        List<String> findings = new ArrayList<>();
        for (int i = 1; i < sentences.length && findings.size() < 5; i++) {
            String s = sentences[i].strip();
            if (!s.isEmpty()) {
                findings.add(s);
            }
        }
        if (findings.isEmpty()) {
            findings = List.of("No additional findings parsed");
        }

        String followUp = trimmed.toLowerCase().contains("follow up")
                || trimmed.toLowerCase().contains("follow-up")
                ? "Follow-up explicitly mentioned in note"
                : "Routine follow-up recommended";

        return new GenAiResult(chiefComplaint, findings, followUp, MODEL);
    }

    @Override
    public String modelName() {
        return MODEL;
    }

    /** Exposed for unit testing the sentence-splitting heuristic. */
    static List<String> splitSentences(String text) {
        if (text == null || text.strip().isEmpty()) {
            return List.of();
        }
        return Arrays.stream(text.strip().split("(?<=[.!?])\\s+")).toList();
    }
}
