package com.shishir.clinicalgenai;

import com.shishir.clinicalgenai.service.GenAiResult;
import com.shishir.clinicalgenai.service.StubGenAiClient;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Eval harness: runs every synthetic note through the GenAI client and
 * asserts a well-formed structured result. Mirrors the DocPilot eval
 * approach - a small, repeatable check that catches regressions and
 * provider drift. Run with: mvn test -Dtest=EvalHarnessTest
 */
class EvalHarnessTest {

    private final StubGenAiClient client = new StubGenAiClient();

    @TestFactory
    Stream<DynamicTest> structuresEverySyntheticNote() {
        List<String> notes = loadNotes();
        assertThat(notes).isNotEmpty();

        List<DynamicTest> tests = new ArrayList<>();
        for (int i = 0; i < notes.size(); i++) {
            String note = notes.get(i);
            tests.add(DynamicTest.dynamicTest("note-" + (i + 1), () -> {
                GenAiResult r = client.structure(note);
                assertThat(r.chiefComplaint()).isNotBlank();
                assertThat(r.keyFindings()).isNotEmpty();
                assertThat(r.suggestedFollowUp()).isNotBlank();
            }));
        }
        return tests.stream();
    }

    private List<String> loadNotes() {
        List<String> notes = new ArrayList<>();
        try (InputStream in = getClass().getResourceAsStream("/synthetic_notes.txt");
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.isBlank()) {
                    notes.add(line.strip());
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Could not load synthetic notes", e);
        }
        return notes;
    }
}
