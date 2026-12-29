package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.application.importing.usecase.StoreDemoDocumentsUseCase;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.DemoDataSeeder;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.stream.Stream;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.utils.constants.DemoDatabaseConstants.FILE_NAME;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.utils.constants.DemoDatabaseConstants.FOLDER_PREFIX;

/** Creates a throwaway database filled with synthetic data, so the user's real database is never touched. */
public final class DemoDatabase {

    private DemoDatabase() {
    }

    /** A new temporary folder holding a seeded database; the folder is removed at exit, best effort. */
    // S5443: the JDK creates temporary files and folders readable by their owner only.
    @SuppressWarnings("java:S5443")
    public static Path createSeeded() {
        try {
            Path folder = Files.createTempDirectory(FOLDER_PREFIX);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> deleteQuietly(folder), "demo-cleanup"));
            Path file = folder.resolve(FILE_NAME);
            SqliteDatabase database = SqliteDatabase.open(file);
            new DemoDataSeeder(new StoreDemoDocumentsUseCase(new DocumentCommandAdapter(database)), Instant::now).seed();
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot create the demo database", e);
        }
    }

    private static void deleteQuietly(Path folder) {
        try (Stream<Path> paths = Files.walk(folder)) {
            paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Best effort: the operating system cleans the temporary folder eventually.
                }
            });
        } catch (IOException ignored) {
            // Best effort, see above.
        }
    }
}
