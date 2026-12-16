package com.gildedrose;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Approval test: runs the TextTest fixture for 30 days and compares its output
 * with the approved snapshot in src/test/resources/approved/ThirtyDays.txt.
 */
class GoldenMasterTest {

    @Test
    void thirtyDaysMatchesApprovedOutput() throws IOException {
        assertEquals(approved(), runFixture("30"));
    }

    private static String runFixture(String... args) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (PrintStream capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            TexttestFixture.main(args);
        } finally {
            System.setOut(original);
        }
        return normalize(buffer.toString(StandardCharsets.UTF_8));
    }

    private static String approved() throws IOException {
        try (InputStream in = GoldenMasterTest.class.getResourceAsStream("/approved/ThirtyDays.txt")) {
            return normalize(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static String normalize(String s) {
        return s.replace("\r\n", "\n").strip();
    }
}
