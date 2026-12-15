package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Per-test scratch folders under {@code build/test-work}, relative to the module directory where Gradle runs tests.
 *
 * <p>JUnit's {@code @TempDir} fails the test when Windows still holds a SQLite file open (WAL and journal files linger
 * for a moment after the connection closes). These folders live under {@code build/} instead, and their removal is
 * best-effort with a few retries: it never fails a test. {@code gradlew clean} removes whatever is left.
 */
public final class TestWorkDirs {

    private static final Path ROOT = Path.of("build", "test-work");
    private static final int DELETE_ATTEMPTS = 5;
    private static final long DELETE_RETRY_MILLIS = 100;

    private TestWorkDirs() {
    }

    /** A fresh, empty, absolute folder for one test, named with the given prefix. */
    public static Path create(String prefix) {
        try {
            Files.createDirectories(ROOT);
            return Files.createTempDirectory(ROOT, prefix).toAbsolutePath();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create a test work folder", e);
        }
    }

    /**
     * Removes the folder and everything in it, deepest entries first. Each entry is retried a few times with a short
     * pause; anything still locked is left behind. Never throws.
     */
    public static void deleteQuietly(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(TestWorkDirs::deleteWithRetries);
        } catch (IOException | RuntimeException ignored) {
            // Walk failed or an entry is still held by Windows: acceptable for a build-folder scratch area.
        }
    }

    private static void deleteWithRetries(Path path) {
        for (int attempt = 1; attempt <= DELETE_ATTEMPTS; attempt++) {
            try {
                Files.deleteIfExists(path);
                return;
            } catch (IOException | RuntimeException ignored) {
                if (attempt == DELETE_ATTEMPTS) {
                    return;
                }
                pause();
            }
        }
    }

    private static void pause() {
        try {
            Thread.sleep(DELETE_RETRY_MILLIS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
