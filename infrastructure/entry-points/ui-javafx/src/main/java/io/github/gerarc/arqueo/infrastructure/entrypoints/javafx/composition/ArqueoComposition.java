package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition;

import io.github.gerarc.arqueo.application.coverage.usecase.GetCoverageReportUseCase;
import io.github.gerarc.arqueo.application.importing.usecase.ImportStatementsUseCase;
import io.github.gerarc.arqueo.application.statement.utils.StatementParserRegistry;
import io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.source.adapter.PdfFileSourceAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentCommandAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.importing.adapter.DocumentQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.adapter.StatementQueryAdapter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaSavingsParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.NuAccountParser;
import java.nio.file.Path;
import java.util.List;

/**
 * Builds the object graph of the application once. This is the only place that knows the adapters and
 * wires them to the use cases, by manual constructor injection.
 */
public final class ArqueoComposition {

    private final ImportStatementsServicePort importStatements;
    private final GetCoverageReportServicePort coverage;

    /**
     * Opens (and migrates) the database and wires the use cases.
     *
     * @param databaseFile SQLite file; created with its parent folders when absent
     * @param passwords    where PDF passwords come from
     */
    public ArqueoComposition(Path databaseFile, PdfPasswordProvider passwords) {
        SqliteDatabase database = SqliteDatabase.open(databaseFile);
        DocumentCommandAdapter documentCommands = new DocumentCommandAdapter(database);
        DocumentQueryAdapter documentQueries = new DocumentQueryAdapter(database);
        StatementQueryAdapter statementQueries = new StatementQueryAdapter(database);

        this.importStatements = new ImportStatementsUseCase(
                new PdfFileSourceAdapter(),
                new PdfBoxTextExtractor(),
                passwords,
                parserRegistry(),
                documentCommands,
                ClockPort.system());
        this.coverage = new GetCoverageReportUseCase(statementQueries, documentQueries);
    }

    /** The statement strategies are listed here and nowhere else (ADR 0012). */
    public static StatementParserRegistry parserRegistry() {
        return new StatementParserRegistry(List.of(new BancolombiaSavingsParser(), new NuAccountParser()));
    }

    public ImportStatementsServicePort importStatements() {
        return importStatements;
    }

    public GetCoverageReportServicePort coverage() {
        return coverage;
    }
}
