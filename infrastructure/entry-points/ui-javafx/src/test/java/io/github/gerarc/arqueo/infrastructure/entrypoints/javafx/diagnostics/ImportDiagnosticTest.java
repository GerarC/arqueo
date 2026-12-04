package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.support.TestWorkDirs;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/** Runs the diagnostic entry point in-process with a temporary database; never touches the user's data folder. */
class ImportDiagnosticTest {

    private Path tempDir;

    private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
    private final PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
    private final PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);

    @BeforeEach
    void createEmptyWorkFolder() {
        tempDir = TestWorkDirs.create("diagnostic-");
    }

    @AfterEach
    void removeWorkFolderBestEffort() {
        TestWorkDirs.deleteQuietly(tempDir);
    }

    private int run(String... args) {
        return ImportDiagnostic.run(args, out, err);
    }

    private String stdout() {
        return outBytes.toString(StandardCharsets.UTF_8);
    }

    private String stderr() {
        return errBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    void noArgumentsIsAUsageErrorWithExitCodeOne() {
        assertThat(run()).isEqualTo(1);
        assertThat(stderr()).contains("Usage: [--db <file>] [--prompt] <path>...");
        assertThat(stdout()).isEmpty();
    }

    @Test
    void onlyOptionsWithoutAPathIsAUsageError() {
        assertThat(run("--db", tempDir.resolve("only-options.db").toString())).isEqualTo(1);
        assertThat(run("--prompt")).isEqualTo(1);
        assertThat(stderr()).contains("Usage:");
    }

    @Test
    void dbOptionWithoutValueIsAUsageError() {
        assertThat(run("--db")).isEqualTo(1);
        assertThat(stderr()).contains("Usage:");
    }

    @Test
    void unknownOptionIsAUsageErrorAndNothingIsImported() {
        assertThat(run("--unknown", tempDir.toString())).isEqualTo(1);
        assertThat(stderr()).contains("Usage:");
        assertThat(stdout()).isEmpty();
    }

    @Test
    void emptyFolderPrintsZeroTotalsAndZeroAccounts() throws IOException {
        Path folder = Files.createDirectories(tempDir.resolve("empty-folder"));
        Path db = tempDir.resolve("empty-run").resolve("arqueo.db");

        int code = run("--db", db.toString(), folder.toString());

        assertThat(code).isZero();
        assertThat(stdout().lines()).containsExactly(
                "Totals: files=0 imported=0 alreadyImported=0 failed=0 unsupported=0",
                "Coverage: accounts=0",
                "Rejected documents: 0",
                "Internal transfers: created=0 active=0");
        assertThat(stderr()).isEmpty();
    }

    @Test
    void databaseIsCreatedAtTheGivenPathAndNoDatabaseAppearsInTheWorkingFolder() throws IOException {
        Path workingFolder = Path.of("").toAbsolutePath();
        List<Path> before = databasesIn(workingFolder);
        Path folder = Files.createDirectories(tempDir.resolve("db-folder"));
        Path db = tempDir.resolve("chosen").resolve("chosen.db");

        assertThat(run("--db", db.toString(), folder.toString())).isZero();

        assertThat(db).exists();
        assertThat(databasesIn(workingFolder)).isEqualTo(before);
    }

    @Test
    void textFileInsideAFolderIsSkippedSoNothingIsReported() throws IOException {
        Path folder = Files.createDirectories(tempDir.resolve("text-only"));
        Files.writeString(folder.resolve("notes.pdf"), "plain text named like a PDF");

        int code = run("--db", tempDir.resolve("text-only.db").toString(), folder.toString());

        assertThat(code).isZero();
        assertThat(stdout()).contains("Totals: files=0 imported=0 alreadyImported=0 failed=0 unsupported=0");
    }

    @Test
    void explicitNonPdfFileIsReportedAsUnsupportedNotAPdfWithoutItsName() throws IOException {
        Path notes = tempDir.resolve("synthetic-private-notes.txt");
        Files.writeString(notes, "plain text");

        int code = run("--db", tempDir.resolve("explicit.db").toString(), notes.toString());

        assertThat(code).isZero();
        assertThat(stdout().lines()).contains(
                "#1 UNSUPPORTED sha=" + sha12(notes) + " reason=NOT_A_PDF",
                "Totals: files=1 imported=0 alreadyImported=0 failed=0 unsupported=1");
        assertThat(stdout()).doesNotContain("synthetic-private-notes").doesNotContain(tempDir.toString());
    }

    @Test
    void missingPathIsReportedWithoutHashAndDoesNotStopTheRun() {
        Path missing = tempDir.resolve("no-such-statement.pdf");

        int code = run("--db", tempDir.resolve("missing.db").toString(), missing.toString());

        assertThat(code).isZero();
        assertThat(stdout().lines()).contains("#1 UNSUPPORTED sha=- reason=NOT_A_PDF");
        assertThat(stdout()).doesNotContain("no-such-statement");
    }

    @Test
    void pdfThatCannotBeReadIsReportedAsFailedWithItsHashPrefix() throws IOException {
        Path broken = tempDir.resolve("broken-statement.pdf");
        Files.writeString(broken, "%PDF-1.4\nsynthetic truncated body");

        int code = run("--db", tempDir.resolve("broken.db").toString(), broken.toString());

        assertThat(code).isZero();
        assertThat(stdout().lines()).anySatisfy(line -> {
            assertThat(line).startsWith("#1 FAILED sha=" + sha12(broken) + " code=");
            assertThat(line).doesNotContain("broken-statement");
        });
        assertThat(stdout()).contains("Totals: files=1 imported=0 alreadyImported=0 failed=1 unsupported=0");
    }

    @Test
    void unexpectedFailureExitsWithTwoAndPrintsOnlyTheExceptionType() throws IOException {
        // The parent of the database path is a regular file, so the database folder cannot be created.
        Path blocker = Files.writeString(tempDir.resolve("blocker-file"), "not a folder");
        Path db = blocker.resolve("arqueo.db");
        Path folder = Files.createDirectories(tempDir.resolve("unused-folder"));

        int code = run("--db", db.toString(), folder.toString());

        assertThat(code).isEqualTo(2);
        assertThat(stderr().lines()).containsExactly("Unexpected failure: SqliteAdapterException");
        assertThat(stderr()).doesNotContain(tempDir.toString());
        assertThat(stdout()).isEmpty();
    }

    private static String sha12(Path file) throws IOException {
        return Sha256.of(file).substring(0, 12);
    }

    private static List<Path> databasesIn(Path folder) throws IOException {
        try (Stream<Path> entries = Files.list(folder)) {
            return entries.filter(path -> path.getFileName().toString().endsWith(".db")).sorted().toList();
        }
    }
}
