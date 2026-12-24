package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.FindStatementParserUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.ParseStatementUseCase;
import io.github.gerarc.arqueo.application.statement.usecase.GetParserRevisionUseCase;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.importing.service.FailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultDocumentReader;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultFailureRecorder;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultImportNotifier;
import io.github.gerarc.arqueo.application.importing.service.impl.DefaultStatementStorage;
import io.github.gerarc.arqueo.application.importing.service.impl.SystemImportLog;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.spi.EventPublisherPort;
import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.utils.Sha256;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.support.TestWorkDirs;
import io.github.gerarc.arqueo.tools.fixtures.FixtureJson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Real pipeline on a temporary folder and a temporary database: real file source, real SQLite adapters, real use
 * cases and the real parsers. Only the PDF text extraction is replaced by a fake that returns the committed
 * SYNTHETIC extraction fixtures, keyed by the SHA-256 of the temporary file.
 */
class ImportEndToEndTest {

    private static final Path BANCOLOMBIA_FIXTURES = Path.of("..", "..", "..", "driven-adapters",
            "parsers-bancolombia", "src", "test", "resources", "fixtures");
    private static final Path NU_FIXTURES = Path.of("..", "..", "..", "driven-adapters", "parsers-nu",
            "src", "test", "resources", "fixtures");
    private static final String BANCOLOMBIA_FIXTURE = "bancolombia-savings-synthetic.json";
    private static final String NU_FIXTURE = "nu-account-synthetic.json";
    /** Account numbers as they appear in the synthetic fixtures; checked against the fixtures in the test. */
    private static final String BANCOLOMBIA_NUMBER = "00012345678";
    private static final String NU_NUMBER = "70318264";

    private static final String BANCOLOMBIA_FILE = "bancolombia-synthetic-statement.pdf";
    private static final String NU_FILE = "nu-synthetic-statement.pdf";
    private static final String UNRELATED_FILE = "unrelated-synthetic-document.pdf";

    private Path tempDir;
    private Path statements;
    private Path database;
    private ExtractedDocument bancolombiaFixture;
    private ExtractedDocument nuFixture;
    private final Map<String, ExtractedDocument> extractionsBySha = new HashMap<>();

    @BeforeEach
    void createSyntheticFilesAndFakeExtractions() throws IOException {
        tempDir = TestWorkDirs.create("e2e-");
        assertThat(BANCOLOMBIA_FIXTURES).as("fixtures folder reachable from the module directory").isDirectory();
        assertThat(NU_FIXTURES).as("fixtures folder reachable from the module directory").isDirectory();
        bancolombiaFixture = FixtureJson.read(BANCOLOMBIA_FIXTURES.resolve(BANCOLOMBIA_FIXTURE));
        nuFixture = FixtureJson.read(NU_FIXTURES.resolve(NU_FIXTURE));
        assertThat(words(bancolombiaFixture)).contains(BANCOLOMBIA_NUMBER);
        assertThat(words(nuFixture)).contains(NU_NUMBER);

        statements = Files.createDirectories(tempDir.resolve("statements"));
        database = tempDir.resolve("data").resolve("arqueo-e2e.db");
        Path bancolombia = writeSyntheticPdf(statements.resolve(BANCOLOMBIA_FILE), "bancolombia");
        Path nu = writeSyntheticPdf(statements.resolve(NU_FILE), "nu");
        Path unrelated = writeSyntheticPdf(statements.resolve(UNRELATED_FILE), "unrelated");

        // The fixture's own sha256 belongs to the original PDF; the temporary file gets its real hash.
        extractionsBySha.put(Sha256.of(bancolombia), withSha(bancolombiaFixture, Sha256.of(bancolombia)));
        extractionsBySha.put(Sha256.of(nu), withSha(nuFixture, Sha256.of(nu)));
        extractionsBySha.put(Sha256.of(unrelated), new ExtractedDocument(Sha256.of(unrelated), List.of(
                new PageContent(1, 612.0, 792.0, List.of(new TextWord("SYNTHETIC", 40, 60, 60, 8))))));
    }

    @AfterEach
    void removeWorkFolderBestEffort() {
        TestWorkDirs.deleteQuietly(tempDir);
    }

    @Test
    void firstRunImportsBothStatementsAndReportsTheUnknownOneAsUnsupported() {
        ImportReport report = importer().importStatements(new ImportRequest(List.of(statements)));

        assertThat(report.results()).hasSize(3);
        assertThat(report.importedCount()).isEqualTo(2);
        assertThat(report.unsupportedCount()).isEqualTo(1);
        assertThat(report.alreadyImportedCount()).isZero();
        assertThat(report.failedCount()).isZero();

        Imported bancolombia = (Imported) report.results().get(0);
        Imported nu = (Imported) report.results().get(1);
        assertThat(bancolombia.account().last4()).isEqualTo(BANCOLOMBIA_NUMBER.substring(7));
        assertThat(nu.account().last4()).isEqualTo(NU_NUMBER.substring(4));
        assertThat(bancolombia.parserId()).isNotEqualTo(nu.parserId());
        assertThat(report.results().get(2)).isInstanceOfSatisfying(Unsupported.class,
                unsupported -> assertThat(unsupported.reason())
                        .isEqualTo(UnsupportedReason.NO_PARSER));
    }

    @Test
    void secondRunRecognisesTheImportedStatementsAndLeavesTheMovementsUnchanged() throws SQLException {
        importer().importStatements(new ImportRequest(List.of(statements)));
        long movementsAfterFirstRun = count("movement");
        long sourcesAfterFirstRun = count("movement_source");
        assertThat(movementsAfterFirstRun).isPositive();

        ImportReport second = importer().importStatements(new ImportRequest(List.of(statements)));

        assertThat(second.alreadyImportedCount()).isEqualTo(2);
        assertThat(second.importedCount()).isZero();
        assertThat(second.unsupportedCount()).isEqualTo(1);
        assertThat(count("movement")).isEqualTo(movementsAfterFirstRun);
        assertThat(count("movement_source")).isEqualTo(sourcesAfterFirstRun);
    }

    @Test
    void coverageHasOneCoveredRangePerAccountWithoutGaps() {
        importer().importStatements(new ImportRequest(List.of(statements)));

        CoverageReport coverage = new GetCoverageReportUseCase(
                new StatementQueryAdapter(SqliteDatabase.open(database))::findOverviews,
                new DocumentQueryAdapter(SqliteDatabase.open(database))::findRejected).getCoverageReport();

        assertThat(coverage.accounts()).hasSize(2);
        for (AccountCoverage account : coverage.accounts()) {
            assertThat(account.covered()).hasSize(1);
            assertThat(account.gaps()).isEmpty();
            assertThat(account.balanceBreaks()).isEmpty();
            assertThat(account.documents()).hasSize(1);
        }
        assertThat(coverage.accounts()).extracting(account -> account.account().last4())
                .containsExactlyInAnyOrder(BANCOLOMBIA_NUMBER.substring(7), NU_NUMBER.substring(4));
        assertThat(coverage.rejectedDocuments()).singleElement().satisfies(rejected -> {
            assertThat(rejected.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
            assertThat(rejected.sha256()).isEqualTo(Sha256.of(statements.resolve(UNRELATED_FILE)));
        });
    }

    @Test
    void databaseHoldsNoFullAccountNumberNoFileNameAndNoTemporaryPath() throws SQLException {
        importer().importStatements(new ImportRequest(List.of(statements)));
        importer().importStatements(new ImportRequest(List.of(statements)));

        List<String> values = allTextValues();

        assertThat(values).as("text values scanned").hasSizeGreaterThan(20);
        // Positive control: the scan really reads the document hashes, so an empty result means something.
        String bancolombiaSha = sha(statements.resolve(BANCOLOMBIA_FILE));
        assertThat(values).as("control: a stored hash is found").anyMatch(value -> value.contains(bancolombiaSha));

        for (String forbidden : List.of(BANCOLOMBIA_NUMBER, NU_NUMBER, BANCOLOMBIA_FILE, NU_FILE, UNRELATED_FILE,
                statements.toString(), tempDir.toString())) {
            assertThat(values).as("no stored value contains %s", forbidden)
                    .noneMatch(value -> value.contains(forbidden));
        }
    }

    @Test
    void rejectedDocumentsAreStoredWithTheirCodeOnlyNotWithTheirContent() {
        importer().importStatements(new ImportRequest(List.of(statements)));

        List<DocumentOverview> rejected = new DocumentQueryAdapter(SqliteDatabase.open(database)).findRejected();

        assertThat(rejected).singleElement().satisfies(overview -> {
            assertThat(overview.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
            assertThat(overview.code()).isNotBlank();
            assertThat(overview.params()).isEmpty();
        });
    }

    private ImportStatementsUseCase importer() {
        SqliteDatabase opened = SqliteDatabase.open(database);
        DocumentCommandPort documents = new DocumentCommandAdapter(opened);
        StatementParserRegistry registry = ArqueoComposition.parserRegistry();
        FailureRecorder failures = new DefaultFailureRecorder(documents, ClockPort.system());
        return new ImportStatementsUseCase(
                new PdfFileSourceAdapter(),
                documents,
                new GetParserRevisionUseCase(registry),
                new DefaultDocumentReader(new OpenProtectedDocumentUseCase(new FakeExtraction(), PdfPasswordProvider.none()),
                        new FindStatementParserUseCase(registry), new ParseStatementUseCase(registry), failures),
                new DefaultStatementStorage(documents, ClockPort.system()),
                failures,
                new DefaultImportNotifier(() -> new TransferDetectionResult(0, 0), () -> new ApplyResult(0, 0, 0),
                        EventPublisherPort.none()),
                new SystemImportLog());
    }

    /** Returns the committed synthetic extraction for the file's hash; an unknown file is a test error. */
    private final class FakeExtraction implements PdfTextExtractor {
        @Override
        public ExtractedDocument extract(Path file, Optional<char[]> password) {
            ExtractedDocument document = extractionsBySha.get(sha(file));
            if (document == null) {
                throw new IllegalStateException("No synthetic extraction registered for this test file");
            }
            return document;
        }
    }

    private static String sha(Path file) {
        try {
            return Sha256.of(file);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static ExtractedDocument withSha(ExtractedDocument fixture, String sha256) {
        return new ExtractedDocument(sha256, fixture.pages());
    }

    private static Path writeSyntheticPdf(Path file, String label) throws IOException {
        // Minimal bytes with the PDF marker: the extraction itself is faked for these files.
        Files.writeString(file, "%PDF-1.4\n% synthetic " + label + " file\n", StandardCharsets.US_ASCII);
        return file;
    }

    private static List<String> words(ExtractedDocument document) {
        List<String> words = new ArrayList<>();
        document.pages().forEach(page -> page.words().forEach(word -> words.add(word.text())));
        return words;
    }

    private long count(String table) throws SQLException {
        try (Connection connection = connect();
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("SELECT COUNT(*) FROM \"" + table + "\"")) {
            rows.next();
            return rows.getLong(1);
        }
    }

    /** Every value of every column whose declared type is textual, read straight from SQLite. */
    private List<String> allTextValues() throws SQLException {
        List<String> values = new ArrayList<>();
        try (Connection connection = connect();
             Statement statement = connection.createStatement()) {
            List<String> tables = new ArrayList<>();
            try (ResultSet rows = statement.executeQuery(
                    "SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'")) {
                while (rows.next()) {
                    tables.add(rows.getString(1));
                }
            }
            for (String table : tables) {
                List<String> textColumns = new ArrayList<>();
                try (ResultSet columns = statement.executeQuery("PRAGMA table_info(\"" + table + "\")")) {
                    while (columns.next()) {
                        String type = columns.getString("type").toUpperCase(java.util.Locale.ROOT);
                        if (type.contains("TEXT") || type.contains("CHAR") || type.contains("CLOB")) {
                            textColumns.add(columns.getString("name"));
                        }
                    }
                }
                for (String column : textColumns) {
                    try (ResultSet rows = statement.executeQuery(
                            "SELECT CAST(\"" + column + "\" AS TEXT) FROM \"" + table + "\" WHERE \""
                                    + column + "\" IS NOT NULL")) {
                        while (rows.next()) {
                            values.add(rows.getString(1));
                        }
                    }
                }
            }
        }
        return values;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite:" + database.toAbsolutePath());
    }
}
