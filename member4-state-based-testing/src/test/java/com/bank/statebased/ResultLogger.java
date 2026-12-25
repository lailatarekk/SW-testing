package com.bank.statebased;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

/**
 * Prints one line per executed test ("[PASS] ST05 ...") and records it in
 * target/state-test-results.csv so the actual results can be copied into the report.
 */
public class ResultLogger implements TestWatcher {

    private static final Path CSV = Path.of("target", "state-test-results.csv");

    @Override
    public void testSuccessful(ExtensionContext ctx) {
        log(ctx, "PASS", null);
    }

    @Override
    public void testFailed(ExtensionContext ctx, Throwable cause) {
        log(ctx, "FAIL", cause.getMessage());
    }

    @Override
    public void testDisabled(ExtensionContext ctx, Optional<String> reason) {
        log(ctx, "SKIP", reason.orElse(""));
    }

    private static synchronized void log(ExtensionContext ctx, String status, String detail) {
        String name = ctx.getDisplayName();
        System.out.println("  [" + status + "] " + name + (detail == null ? "" : "  -> " + detail));
        try {
            Files.createDirectories(CSV.getParent());
            String line = status + "," + ctx.getRequiredTestClass().getSimpleName() + ",\""
                    + name.replace("\"", "'") + "\"" + System.lineSeparator();
            Files.writeString(CSV, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // logging must never break a test
        }
    }
}
