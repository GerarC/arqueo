package io.github.gerarc.arqueo.application.importing.usecase;

import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.application.statement.service.impl.DefaultStatementParserRegistry;
import java.util.Optional;
import java.util.UUID;
import io.github.gerarc.arqueo.application.importing.utils.constants.OverlapCheckConstants;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.Reason;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.importing.model.*;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportCounts;
import io.github.gerarc.arqueo.domain.importing.model.ImportEnded;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.KnownDocument;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.importing.model.SourceFile;
import io.github.gerarc.arqueo.domain.importing.model.SourceFileKind;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.importing.model.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.spi.DocumentCommandPort;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ImportStatementsUseCaseTest {

    private static final String SHA = "a".repeat(64);
    private static final String OTHER_SHA = "b".repeat(64);
    private static final Path FILE = Path.of("inbox", "first-statement.pdf");
    private static final Path OTHER_FILE = Path.of("inbox", "second-statement.pdf");
    private static final Instant NOW = Instant.parse("2026-06-01T10:00:00Z");
    private static final ImportRequest REQUEST = new ImportRequest(List.of(Path.of("inbox")));
    private static final ExtractedDocument DOCUMENT = new ExtractedDocument(SHA, List.of());
    private static final Account ACCOUNT =
            Account.identify(new Institution("example-bank"), AccountKind.SAVINGS, "900011112222");
    private static final StatementPeriod JANUARY =
            new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31));

    private FakeDocumentFileSource files;
    private FakePdfTextExtractor extractor;
    private FakeDocumentCommandPort store;

    @BeforeEach
    void setUp() {
        files = new FakeDocumentFileSource();
        extractor = new FakePdfTextExtractor();
        store = new FakeDocumentCommandPort();
    }

    private ImportStatementsUseCase useCase(StatementParser... parsers) {
        return ImportUseCases.statements(files, extractor, PdfPasswordProvider.none(),
                new DefaultStatementParserRegistry(List.of(parsers)), store, new FakeClock(NOW),
                () -> new TransferDetectionResult(0, 0));
    }

    private static SourceFile pdf(Path path, String sha) {
        return new SourceFile(path, Optional.of(sha), SourceFileKind.PDF);
    }

    private static FileImportResult onlyResult(ImportReport report) {
        assertThat(report.results()).hasSize(1);
        return report.results().get(0);
    }

    private static LocalDate day(int dayOfJanuary) {
        return LocalDate.of(2026, 1, dayOfJanuary);
    }

    private static Transaction movement(LocalDate date, String amount, String description, int line) {
        return new Transaction(date, Money.of(amount, "COP"), description, TransactionType.PURCHASE,
                Optional.empty(), Optional.empty(), new SourceRef(SHA, 1, line));
    }

    private static List<Transaction> twoMovements() {
        return List.of(
                movement(day(5), "-9500", "Compra Tienda Ejemplo", 5),
                movement(day(20), "50000", "Deposito Ejemplo", 6));
    }

    private static AccountStatement statement(List<Transaction> transactions, ReconciliationStatus status) {
        SourceRef ref = new SourceRef(SHA, 1, 1);
        SourcedMoney opening = new SourcedMoney(Money.of("80000", "COP"), ref);
        SourcedMoney closing = new SourcedMoney(Money.of("138000", "COP"), ref);
        return new AccountStatement(SHA, ACCOUNT, JANUARY, opening, closing, transactions,
                new AccountStatementSummary(closing, opening),
                status);
    }

    private static StatementParser parserReturning(String id, List<Transaction> transactions) {
        return FakeStatementParser.parsing(id, statement(transactions, ReconciliationStatus.RECONCILED));
    }

    @Test
    void importsANewStatementAndReportsItsNewAndMatchedMovements() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        store.withCountsToReturn(new ImportCounts(2, 1));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.importedCount()).isEqualTo(1);
        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.sha256()).isEqualTo(SHA);
            assertThat(imported.parserId()).isEqualTo("example-parser");
            assertThat(imported.account()).isEqualTo(ACCOUNT);
            assertThat(imported.period()).isEqualTo(JANUARY);
            assertThat(imported.newMovements()).isEqualTo(2);
            assertThat(imported.matchedMovements()).isEqualTo(1);
            assertThat(imported.issues()).isEmpty();
        });
        assertThat(store.savedImports()).singleElement().satisfies(saved -> {
            assertThat(saved.documentId()).isEqualTo(FactIds.document(SHA));
            assertThat(saved.statements()).singleElement().satisfies(statement -> {
                assertThat(statement.ordinal()).isZero();
                assertThat(statement.keys()).hasSize(2);
                assertThat(statement.keys()).isEqualTo(MovementKey.listOf(twoMovements()));
            });
        });
    }

    @Test
    void theListenersAreToldOnceWhenTheImportEndsAndTheirFailureDoesNotFailIt() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        List<ImportReport> told = new java.util.ArrayList<>();
        ImportStatementsUseCase useCase = ImportUseCases.statements(files, extractor, PdfPasswordProvider.none(),
                new DefaultStatementParserRegistry(List.of(parserReturning("example-parser", twoMovements()))), store,
                new FakeClock(NOW), () -> new TransferDetectionResult(0, 0), () -> new ApplyResult(0, 0, 0),
                event -> {
                    told.add(((ImportEnded) event).report());
                    throw new IllegalStateException("a listener that fails");
                });

        ImportReport report = useCase.importStatements(REQUEST);

        assertThat(told).containsExactly(report);
        assertThat(report.importedCount()).isEqualTo(1);
    }

    @Test
    void aFileAlreadyImportedIsSkippedWithoutReadingItAgain() {
        store.withKnown(new KnownDocument(FactIds.document(SHA), SHA, DocumentStatus.IMPORTED,
                Optional.of("example-parser"), 1));
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new AlreadyImported(SHA));
        assertThat(extractor.calls()).isZero();
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void theSameFileTwiceInOneRunIsReadOnceAndTheSecondCopyIsAlreadyImported() {
        files.add(pdf(FILE, SHA)).add(pdf(OTHER_FILE, SHA));
        extractor.prepare(FILE, DOCUMENT).prepare(OTHER_FILE, DOCUMENT);

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.results()).hasSize(2);
        assertThat(report.results().get(0)).isInstanceOf(Imported.class);
        assertThat(report.results().get(1)).isEqualTo(new AlreadyImported(SHA));
        assertThat(extractor.calls()).isEqualTo(1);
        assertThat(store.savedImports()).hasSize(1);
    }

    @Test
    void aWrongPasswordIsAFailedImportAndIsRecordedByItsHash() {
        files.add(pdf(FILE, SHA));
        extractor.fail(FILE, new PdfExtractionException(Reason.WRONG_PASSWORD, Map.of()));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.failedCount()).isEqualTo(1);
        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "pdf.extraction.WRONG_PASSWORD", Map.of()));
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.sha256()).isEqualTo(SHA);
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
            assertThat(rejection.code()).isEqualTo("pdf.extraction.WRONG_PASSWORD");
            assertThat(rejection.at()).isEqualTo(NOW);
        });
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void fileNamesAndPathsAreStrippedFromThePersistedFailureParams() {
        files.add(pdf(FILE, SHA));
        extractor.fail(FILE, new PdfExtractionException(Reason.UNREADABLE_PDF, Map.of(
                "fileName", "first-statement.pdf",
                "path", "C:\\Example\\Folder\\first-statement.pdf",
                "page", "3")));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Failed.class,
                failed -> assertThat(failed.params()).containsOnly(Map.entry("page", "3")));
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.params()).containsOnly(Map.entry("page", "3")));
    }

    @Test
    void aLayoutProblemIsAFailedImportWithItsPosition() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        StatementParser parser = FakeStatementParser.failing("example-parser",
                new StatementParseException("layoutChanged", 1, 4, Map.of("label", "EXAMPLE-LABEL")));

        ImportReport report = useCase(parser).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(Optional.of(SHA),
                "statement.parse.layoutChanged",
                Map.of("page", "1", "line", "4", "label", "EXAMPLE-LABEL")));
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void aFigureThatDoesNotAddUpIsAFailedImportWithTheCheckName() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        StatementParser parser = FakeStatementParser.failing("example-parser",
                new StatementReconciliationException(Check.CLOSING_BALANCE,
                        new SourceRef(SHA, 1, 9), Money.of("138000", "COP"), Money.of("130000", "COP")));

        ImportReport report = useCase(parser).importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Failed.class, failed -> {
            assertThat(failed.code()).isEqualTo("statement.reconciliation.CLOSING_BALANCE");
            assertThat(failed.params()).containsEntry("check", "CLOSING_BALANCE")
                    .containsEntry("page", "1")
                    .containsEntry("line", "9");
        });
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void severalParsersMatchingTheSameFileIsAFailedImportNotAGuess() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase(
                parserReturning("first-parser", twoMovements()),
                parserReturning("second-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(Optional.of(SHA),
                "statement.ambiguous", Map.of("parsers", "first-parser,second-parser")));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
    }

    @Test
    void aPdfNoParserRecognisesIsUnsupportedAndRecordedAsUnsupported() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase().importStatements(REQUEST);

        assertThat(report.unsupportedCount()).isEqualTo(1);
        assertThat(onlyResult(report)).isEqualTo(new Unsupported(
                Optional.of(SHA), UnsupportedReason.NO_PARSER));
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
            assertThat(rejection.code()).isEqualTo("statement.unsupported");
        });
    }

    @Test
    void aReadableFileThatIsNotAPdfIsUnsupportedWithoutBeingOpened() {
        files.add(new SourceFile(FILE, Optional.of(SHA), SourceFileKind.NOT_PDF));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Unsupported(
                Optional.of(SHA), UnsupportedReason.NOT_A_PDF));
        assertThat(extractor.calls()).isZero();
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.status()).isEqualTo(DocumentStatus.UNSUPPORTED);
            assertThat(rejection.code()).isEqualTo("import.notAPdf");
        });
    }

    @Test
    void anUnreadableFileWithoutAHashIsUnsupportedAndNotRecorded() {
        files.add(new SourceFile(FILE, Optional.empty(), SourceFileKind.UNREADABLE));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Unsupported(
                Optional.empty(), UnsupportedReason.NOT_A_PDF));
        assertThat(extractor.calls()).isZero();
        assertThat(store.savedRejections()).isEmpty();
    }

    @Test
    void aFailedDocumentIsReadAgainOnTheNextRun() {
        files.add(pdf(FILE, SHA));
        extractor.fail(FILE, new PdfExtractionException(Reason.WRONG_PASSWORD, Map.of()));
        ImportStatementsUseCase useCase = useCase(parserReturning("example-parser", twoMovements()));

        ImportReport firstRun = useCase.importStatements(REQUEST);
        extractor.prepare(FILE, DOCUMENT);
        ImportReport secondRun = useCase.importStatements(REQUEST);

        assertThat(firstRun.failedCount()).isEqualTo(1);
        assertThat(extractor.calls()).isEqualTo(2);
        assertThat(onlyResult(secondRun)).isInstanceOf(Imported.class);
        assertThat(store.savedImports()).hasSize(1);
    }

    @Test
    void anExtractedFileWhoseHashIsNotTheListedOneFailsTheImport() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, new ExtractedDocument(OTHER_SHA, List.of()));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "import.shaMismatch", Map.of()));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.sha256()).isEqualTo(SHA);
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
        });
    }

    @Test
    void aStatementMarkedNotReconciledIsNeverStored() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        StatementParser parser = FakeStatementParser.parsing("example-parser",
                statement(twoMovements(), ReconciliationStatus.NOT_RECONCILED));

        ImportReport report = useCase(parser).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "import.notReconciled", Map.of()));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
    }

    @Test
    void aStoredOverlappingStatementThatDisagreesLeavesAWarningOnTheImportedDocument() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        UUID otherDocument = FactIds.document("e".repeat(64));
        store.withOverlapping(new OverlappingStatement(FactIds.statement(otherDocument, 1), otherDocument,
                new StatementPeriod(day(15), LocalDate.of(2026, 2, 15)), List.of()));
        List<Transaction> inTheSharedWindow = List.of(
                movement(day(20), "-7000", "Compra Ejemplo", 5),
                movement(day(25), "-3000", "Retiro Ejemplo", 6));

        ImportReport report = useCase(parserReturning("example-parser", inTheSharedWindow))
                .importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.issues()).singleElement().satisfies(issue -> {
                assertThat(issue.severity()).isEqualTo(Severity.WARNING);
                assertThat(issue.code()).isEqualTo(OverlapCheckConstants.OVERLAP_MISMATCH);
                assertThat(issue.params()).containsEntry("otherDocumentId", otherDocument.toString())
                        .containsEntry("from", "2026-01-15")
                        .containsEntry("to", "2026-01-31")
                        .containsEntry("onlyInThis", "2")
                        .containsEntry("onlyInOther", "0");
            });
        });
        assertThat(store.savedImports()).singleElement()
                .satisfies(saved -> assertThat(saved.issues()).hasSize(1));
    }

    @Test
    void anOverlappingStatementThatAgreesLeavesNoWarning() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        UUID otherDocument = FactIds.document("e".repeat(64));
        store.withOverlapping(new OverlappingStatement(FactIds.statement(otherDocument, 1), otherDocument,
                new StatementPeriod(day(15), LocalDate.of(2026, 2, 15)),
                MovementKey.listOf(twoMovements())));

        ImportReport report = useCase(parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class,
                imported -> assertThat(imported.issues()).isEmpty());
    }

    // ------------------------------------------------------------------ credit card statements

    private static final Account CARD =
            Account.identifyByLast4(new Institution("example-bank"), AccountKind.CREDIT_CARD, "4321");

    private static CardStatement cardStatement(List<Transaction> transactions, ReconciliationStatus status) {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.TOTAL_DEBT, new SourcedMoney(Money.of("9500", "COP"), new SourceRef(SHA, 1, 24)));
        return new CardStatement(SHA, CARD, JANUARY, new SourcedMoney(Money.of("-9500", "COP"),
                new SourceRef(SHA, 2, 1)), transactions, figures, status);
    }

    @Test
    void importsACardStatementAndStoresItsMovementKeysLikeAnAccountStatement() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        store.withCountsToReturn(new ImportCounts(2, 0));
        List<Transaction> movements = twoMovements();

        ImportReport report = useCase(FakeStatementParser.parsing("nu-card",
                cardStatement(movements, ReconciliationStatus.RECONCILED))).importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.parserId()).isEqualTo("nu-card");
            assertThat(imported.account()).isEqualTo(CARD);
            assertThat(imported.period()).isEqualTo(JANUARY);
            assertThat(imported.newMovements()).isEqualTo(2);
            assertThat(imported.issues()).isEmpty();
        });
        assertThat(store.savedImports()).singleElement().satisfies(saved -> {
            assertThat(saved.statements()).singleElement().satisfies(statement -> {
                assertThat(statement.statement()).isInstanceOf(CardStatement.class);
                assertThat(statement.keys()).isEqualTo(MovementKey.listOf(movements));
            });
        });
    }

    @Test
    void aCardStatementThatDoesNotReconcileIsRecordedAsFailedAndNeverStored() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase(FakeStatementParser.parsing("nu-card",
                cardStatement(twoMovements(), ReconciliationStatus.NOT_RECONCILED))).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), NOT_RECONCILED_CODE, Map.of()));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
            assertThat(rejection.code()).isEqualTo(NOT_RECONCILED_CODE);
        });
    }

    @Test
    void aCardStatementAlreadyImportedIsSkippedWithoutBeingReadAgain() {
        store.withKnown(new KnownDocument(FactIds.document(SHA), SHA, DocumentStatus.IMPORTED,
                Optional.of("nu-card"), 1));
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase(FakeStatementParser.parsing("nu-card",
                cardStatement(twoMovements(), ReconciliationStatus.RECONCILED))).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new AlreadyImported(SHA));
        assertThat(extractor.calls()).isZero();
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void theSameCardStatementListedTwiceInOneRunIsImportedOnceAndTheSecondCopyIsAlreadyImported() {
        files.add(pdf(FILE, SHA)).add(pdf(OTHER_FILE, SHA));
        extractor.prepare(FILE, DOCUMENT).prepare(OTHER_FILE, DOCUMENT);
        store.withCountsToReturn(new ImportCounts(2, 0));

        ImportReport report = useCase(FakeStatementParser.parsing("nu-card",
                cardStatement(twoMovements(), ReconciliationStatus.RECONCILED))).importStatements(REQUEST);

        assertThat(report.results()).hasSize(2);
        assertThat(report.results().get(0)).isInstanceOf(Imported.class);
        assertThat(report.results().get(1)).isEqualTo(new AlreadyImported(SHA));
        assertThat(store.savedImports()).hasSize(1);
    }

    private static final String NOT_RECONCILED_CODE = "import.notReconciled";

    private static final String INVENTED_DETAIL = "invented detail 123456789012 in the message";

    private ImportStatementsUseCase useCaseWith(PdfTextExtractor extractor, DocumentCommandPort port,
            StatementParser... parsers) {
        return ImportUseCases.statements(files, extractor, PdfPasswordProvider.none(),
                new DefaultStatementParserRegistry(List.of(parsers)), port, new FakeClock(NOW),
                () -> new TransferDetectionResult(0, 0));
    }

    /** Throws for the first file only, and returns the prepared document for the second one. */
    private static PdfTextExtractor throwsForFirstFileOnly(RuntimeException failure) {
        return (file, passwords) -> {
            if (file.equals(FILE)) {
                throw failure;
            }
            return new ExtractedDocument(OTHER_SHA, List.of());
        };
    }

    @Test
    void anUnexpectedExtractorErrorIsAFailedImportWithoutTheMessageAndTheNextFileIsStillImported() {
        files.add(pdf(FILE, SHA)).add(pdf(OTHER_FILE, OTHER_SHA));
        store.withCountsToReturn(new ImportCounts(2, 0));
        PdfTextExtractor extractor = throwsForFirstFileOnly(new IllegalStateException(INVENTED_DETAIL));

        ImportReport report = useCaseWith(extractor, store, parserReturning("example-parser", twoMovements()))
                .importStatements(REQUEST);

        assertThat(report.results()).hasSize(2);
        assertThat(report.results().get(0)).isEqualTo(new Failed(
                Optional.of(SHA), "import.unexpectedError", Map.of("exception", "IllegalStateException")));
        assertThat(report.results().get(0)).isInstanceOfSatisfying(Failed.class,
                failed -> assertThat(failed.params().values()).noneMatch(value -> value.contains("123456789012")));
        assertThat(report.results().get(1)).isInstanceOf(Imported.class);
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.sha256()).isEqualTo(SHA);
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
            assertThat(rejection.code()).isEqualTo("import.unexpectedError");
            assertThat(rejection.params()).containsOnly(Map.entry("exception", "IllegalStateException"));
        });
        assertThat(store.savedImports()).singleElement()
                .satisfies(saved -> assertThat(saved.sha256()).isEqualTo(OTHER_SHA));
    }

    @Test
    void anUnexpectedParserErrorIsAFailedImportWithoutTheMessage() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        StatementParser parser = FakeStatementParser.failing("example-parser",
                new IllegalArgumentException(INVENTED_DETAIL));

        ImportReport report = useCase(parser).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "import.unexpectedError", Map.of("exception", "IllegalArgumentException")));
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
            assertThat(rejection.params()).containsOnly(Map.entry("exception", "IllegalArgumentException"));
            assertThat(rejection.params().values()).noneMatch(value -> value.contains("123456789012"));
        });
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void anUnexpectedErrorWhileChoosingTheParserIsAFailedImportWithoutTheMessage() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        StatementParser parser = new StatementParser() {
            @Override
            public String id() {
                return "example-parser";
            }

            @Override
            public boolean supports(ExtractedDocument document) {
                throw new IllegalStateException(INVENTED_DETAIL);
            }

            @Override
            public List<Statement> parse(ExtractedDocument document) {
                throw new IllegalStateException("parse must not be reached");
            }
        };

        ImportReport report = useCase(parser).importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "import.unexpectedError", Map.of("exception", "IllegalStateException")));
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
        assertThat(store.savedImports()).isEmpty();
    }

    @Test
    void aFailureOfTheStoreAbortsTheRunInsteadOfBeingReportedAsAFile() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        DocumentCommandPort brokenStore = new DocumentCommandPort() {
            @Override
            public Optional<KnownDocument> findBySha256(String sha256) {
                return Optional.empty();
            }

            @Override
            public List<OverlappingStatement> findOverlapping(UUID accountId, Currency currency,
                    StatementPeriod period) {
                return List.of();
            }

            @Override
            public ImportCounts saveImported(DocumentImport document) {
                throw new IllegalStateException("store is unavailable");
            }

            @Override
            public void saveRejected(DocumentRejection rejection) {
                // not reached in this test
            }

            @Override
            public List<List<UUID>> findMovementIds(UUID documentId) {
                return List.of();
            }

            @Override
            public void replaceReading(DocumentImport reading) {
                // not reached in this test
            }
        };
        ImportStatementsUseCase useCase = useCaseWith(extractor, brokenStore,
                parserReturning("example-parser", twoMovements()));

        assertThatThrownBy(() -> useCase.importStatements(REQUEST))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("store is unavailable");
    }

    // ------------------------------------------------------------------ several currencies in one document

    private static final Currency USD = Currency.getInstance("USD");
    private static final Currency COP = Currency.getInstance("COP");

    private static Transaction movementIn(String currency, LocalDate date, String amount, String description,
            int line) {
        return new Transaction(date, Money.of(amount, currency), description, TransactionType.PURCHASE,
                Optional.empty(), Optional.empty(), new SourceRef(SHA, 1, line));
    }

    /** A statement of the account in the given currency (one section of a multi-currency document). */
    private static AccountStatement statementIn(String currency, List<Transaction> transactions,
            ReconciliationStatus status) {
        SourceRef ref = new SourceRef(SHA, 1, 1);
        SourcedMoney opening = new SourcedMoney(Money.of("100", currency), ref);
        SourcedMoney closing = new SourcedMoney(Money.of("60", currency), ref);
        return new AccountStatement(SHA, ACCOUNT, JANUARY, opening, closing, transactions,
                new AccountStatementSummary(closing, opening),
                status);
    }

    private static List<Transaction> usdMovements() {
        return List.of(movementIn("USD", day(7), "-40", "Compra Ejemplo Exterior", 9));
    }

    @Test
    void aDocumentWithAPesoAndADollarSectionOfTheSameAccountIsOneImportWithOneStatementEach() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        AccountStatement pesos = statement(twoMovements(), ReconciliationStatus.RECONCILED);
        AccountStatement dollars = statementIn("USD", usdMovements(), ReconciliationStatus.RECONCILED);

        ImportReport report = useCase(FakeStatementParser.parsing("example-parser", pesos, dollars))
                .importStatements(REQUEST);

        assertThat(report.importedCount()).isEqualTo(1);
        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.account()).isEqualTo(ACCOUNT);
            assertThat(imported.period()).isEqualTo(JANUARY);
            assertThat(imported.newMovements()).isEqualTo(3);
            assertThat(imported.issues()).isEmpty();
        });
        assertThat(store.savedImports()).singleElement().satisfies(saved -> {
            assertThat(saved.statements()).extracting(ImportedStatement::ordinal).containsExactly(0, 1);
            assertThat(saved.statements())
                    .extracting(statement -> statement.statement().currency().getCurrencyCode())
                    .containsExactly("COP", "USD");
            assertThat(saved.statements().get(1).keys()).isEqualTo(MovementKey.listOf(usdMovements()));
        });
    }

    @Test
    void theOverlapCheckIsRunPerCurrencyOfTheAccount() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        useCase(FakeStatementParser.parsing("example-parser",
                statement(twoMovements(), ReconciliationStatus.RECONCILED),
                statementIn("USD", usdMovements(), ReconciliationStatus.RECONCILED)))
                .importStatements(REQUEST);

        assertThat(store.overlapQueries()).containsExactly(COP, USD);
    }

    @Test
    void anOverlapOfAnotherCurrencyWarnsOnlyOnTheLedgerItBelongsTo() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        UUID otherDocument = FactIds.document("f".repeat(64));
        // A stored USD statement of the same account that disagrees (no movements) on the shared days.
        store.withOverlapping(USD, new OverlappingStatement(FactIds.statement(otherDocument, 1), otherDocument,
                new StatementPeriod(day(15), LocalDate.of(2026, 2, 15)), List.of()));

        // The dollar movement falls inside the shared window (January 15th to 31st).
        List<Transaction> inTheSharedWindow = List.of(movementIn("USD", day(20), "-40", "Compra Ejemplo Exterior", 9));

        ImportReport report = useCase(FakeStatementParser.parsing("example-parser",
                statement(twoMovements(), ReconciliationStatus.RECONCILED),
                statementIn("USD", inTheSharedWindow, ReconciliationStatus.RECONCILED)))
                .importStatements(REQUEST);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class, imported -> {
            assertThat(imported.issues()).singleElement().satisfies(issue -> {
                assertThat(issue.code()).isEqualTo(OverlapCheckConstants.OVERLAP_MISMATCH);
                assertThat(issue.params()).containsEntry("onlyInThis", "1")
                        .containsEntry("onlyInOther", "0")
                        .containsEntry("from", "2026-01-15")
                        .containsEntry("to", "2026-01-31");
            });
        });
    }

    @Test
    void oneNotReconciledSectionFailsTheWholeDocumentAndStoresNothing() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        AccountStatement pesos = statement(twoMovements(), ReconciliationStatus.RECONCILED);
        AccountStatement dollars = statementIn("USD", usdMovements(), ReconciliationStatus.NOT_RECONCILED);

        ImportReport report = useCase(FakeStatementParser.parsing("example-parser", pesos, dollars))
                .importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), NOT_RECONCILED_CODE, Map.of()));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement().satisfies(rejection -> {
            assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED);
            assertThat(rejection.code()).isEqualTo(NOT_RECONCILED_CODE);
        });
    }

    @Test
    void aParserThatReturnsNoStatementIsAFailedImportAndNothingIsStored() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCase(FakeStatementParser.parsingNothing("example-parser"))
                .importStatements(REQUEST);

        assertThat(onlyResult(report)).isEqualTo(new Failed(
                Optional.of(SHA), "import.unexpectedError", Map.of("exception", "EmptyParseResult")));
        assertThat(store.savedImports()).isEmpty();
        assertThat(store.savedRejections()).singleElement()
                .satisfies(rejection -> assertThat(rejection.status()).isEqualTo(DocumentStatus.FAILED));
    }

    // ------------------------------------------------------------------ transfer detection after the batch

    private ImportStatementsUseCase useCaseWithDetection(DetectInternalTransfersServicePort detection,
            StatementParser... parsers) {
        return ImportUseCases.statements(files, extractor, PdfPasswordProvider.none(),
                new DefaultStatementParserRegistry(List.of(parsers)), store, new FakeClock(NOW), detection);
    }

    @Test
    void transferDetectionRunsOnceAfterABatchThatImportedAFile() {
        AtomicInteger calls = new AtomicInteger();
        files.add(pdf(FILE, SHA)).add(pdf(OTHER_FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCaseWithDetection(() -> {
            calls.incrementAndGet();
            return new TransferDetectionResult(0, 0);
        }, parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.importedCount()).isEqualTo(1);
        assertThat(report.results().get(1)).isEqualTo(new AlreadyImported(SHA));
        assertThat(calls.get()).isEqualTo(1);
    }

    @Test
    void transferDetectionIsNotRunWhenEveryFileIsAlreadyImportedOrFailed() {
        AtomicInteger calls = new AtomicInteger();
        store.withKnown(new KnownDocument(FactIds.document(SHA), SHA, DocumentStatus.IMPORTED,
                Optional.of("example-parser"), 1));
        files.add(pdf(FILE, SHA)).add(pdf(OTHER_FILE, OTHER_SHA));
        extractor.fail(OTHER_FILE, new PdfExtractionException(Reason.WRONG_PASSWORD, Map.of()));

        ImportReport report = useCaseWithDetection(() -> {
            calls.incrementAndGet();
            return new TransferDetectionResult(0, 0);
        }, parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.results()).hasSize(2);
        assertThat(report.results().get(0)).isEqualTo(new AlreadyImported(SHA));
        assertThat(report.results().get(1)).isInstanceOf(Failed.class);
        assertThat(report.importedCount()).isZero();
        assertThat(calls.get()).isZero();
    }

    @Test
    void transferDetectionIsNotRunForABatchWithOnlyFailedFiles() {
        AtomicInteger calls = new AtomicInteger();
        files.add(pdf(FILE, SHA));
        extractor.fail(FILE, new PdfExtractionException(Reason.WRONG_PASSWORD, Map.of()));

        ImportReport report = useCaseWithDetection(() -> {
            calls.incrementAndGet();
            return new TransferDetectionResult(0, 0);
        }, parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.failedCount()).isEqualTo(1);
        assertThat(calls.get()).isZero();
    }

    @Test
    void aFailureOfTransferDetectionDoesNotChangeTheImportReportOrTheStoredStatement() {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);

        ImportReport report = useCaseWithDetection(() -> {
            throw new IllegalStateException("detection broke");
        }, parserReturning("example-parser", twoMovements())).importStatements(REQUEST);

        assertThat(report.importedCount()).isEqualTo(1);
        assertThat(report.failedCount()).isZero();
        assertThat(onlyResult(report)).isInstanceOfSatisfying(Imported.class,
                imported -> assertThat(imported.newMovements()).isEqualTo(2));
        assertThat(store.savedImports()).hasSize(1);
    }

    // ------------------------------------------------------------------ reading documents again (ADR 0032)

    private static final ImportRequest READ_AGAIN =
            new ImportRequest(List.of(Path.of("inbox")), ImportProgressListener.NONE, true);

    private static StatementParser newerParser() {
        StatementParser base = parserReturning("example-parser", twoMovements());
        return new StatementParser() {
            public String id() {
                return base.id();
            }

            public int revision() {
                return 2;
            }

            public boolean supports(ExtractedDocument document) {
                return base.supports(document);
            }

            public List<Statement> parse(ExtractedDocument document) {
                return base.parse(document);
            }
        };
    }

    private void storedWithTheFirstRevision(List<List<UUID>> movementIds) {
        files.add(pdf(FILE, SHA));
        extractor.prepare(FILE, DOCUMENT);
        store.withKnown(new KnownDocument(FactIds.document(SHA), SHA, DocumentStatus.IMPORTED,
                Optional.of("example-parser"), 1)).withMovementIds(movementIds);
    }

    private static List<List<UUID>> idsOfTwoMovements() {
        UUID account = statement(twoMovements(), ReconciliationStatus.RECONCILED).account().id();
        return List.of(MovementKey.listOf(twoMovements()).stream()
                .map(key -> FactIds.movement(account, key.value())).toList());
    }

    @Test
    void anImportedFileIsNotOpenedWhenItsParserHasNothingNew() {
        storedWithTheFirstRevision(idsOfTwoMovements());

        ImportReport report = useCase(parserReturning("example-parser", twoMovements()))
                .importStatements(READ_AGAIN);

        assertThat(onlyResult(report)).isInstanceOf(AlreadyImported.class);
        assertThat(extractor.calls()).isZero();
    }

    @Test
    void aNewerParserReadsTheFileAgainOnlyWhenAsked() {
        storedWithTheFirstRevision(idsOfTwoMovements());

        assertThat(onlyResult(useCase(newerParser()).importStatements(REQUEST)))
                .isInstanceOf(AlreadyImported.class);
        assertThat(onlyResult(useCase(newerParser()).importStatements(READ_AGAIN)))
                .isInstanceOf(ReadAgain.class);
        assertThat(store.replacedReadings()).singleElement()
                .satisfies(reading -> assertThat(reading.parserRevision()).isEqualTo(2));
    }

    @Test
    void nothingChangesWhenTheNewReadingHasOtherMovements() {
        storedWithTheFirstRevision(List.of(List.of(UUID.randomUUID())));

        ImportReport report = useCase(newerParser()).importStatements(READ_AGAIN);

        assertThat(onlyResult(report)).isInstanceOfSatisfying(Failed.class,
                failed -> assertThat(failed.code()).isEqualTo("readAgainMovementsDiffer"));
        assertThat(store.replacedReadings()).isEmpty();
    }
}
