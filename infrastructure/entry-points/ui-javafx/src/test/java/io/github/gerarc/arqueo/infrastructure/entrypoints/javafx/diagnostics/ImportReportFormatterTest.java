package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult.UnsupportedReason;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** Synthetic results only: invented accounts, digits and codes. */
class ImportReportFormatterTest {

    private static final String SHA_IMPORTED = "abcdef012345" + "0".repeat(52);
    private static final String SHA_ALREADY = "1234abcd5678" + "1".repeat(52);
    private static final String SHA_FAILED = "fedcba987654" + "2".repeat(52);
    private static final String SHA_UNSUPPORTED = "0f0f0f0f0f0f" + "3".repeat(52);

    private static final Account SAVINGS =
            Account.identify(new Institution("bancolombia"), AccountKind.SAVINGS, "00012345678");

    @Test
    void importedLineShowsParserAccountPeriodCountsAndWarnings() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.Imported(
                SHA_IMPORTED, "bancolombia-savings", SAVINGS,
                new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)),
                3, 1, List.of(new DocumentIssue(DocumentIssue.Severity.WARNING, "OVERLAP_MISMATCH", Map.of())))));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 IMPORTED sha=abcdef012345 parser=bancolombia-savings account=bancolombia ****5678"
                        + " period=2026-01-01..2026-01-31 newMovements=3 matchedMovements=1"
                        + " warnings=OVERLAP_MISMATCH");
    }

    @Test
    void importedLineWithoutWarningsShowsADash() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.Imported(
                SHA_IMPORTED, "nu-account", SAVINGS,
                new StatementPeriod(LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28)),
                0, 0, List.of())));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 IMPORTED sha=abcdef012345 parser=nu-account account=bancolombia ****5678"
                        + " period=2026-02-01..2026-02-28 newMovements=0 matchedMovements=0 warnings=-");
    }

    @Test
    void alreadyImportedLineShowsOnlyTheHashPrefix() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.AlreadyImported(SHA_ALREADY)));

        assertThat(ImportReportFormatter.formatFiles(report))
                .containsExactly("#1 ALREADY_IMPORTED sha=1234abcd5678");
    }

    @Test
    void failedLineShowsCodeAndSortedParameters() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.Failed(
                Optional.of(SHA_FAILED), "statement.NOT_RECONCILED",
                Map.of("page", "3", "difference", "0.50", "attempt", "2"))));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 FAILED sha=fedcba987654 code=statement.NOT_RECONCILED params=attempt=2,difference=0.50,page=3");
    }

    @Test
    void failedWithoutHashAndWithoutParametersShowsDashes() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.Failed(
                Optional.empty(), "pdf.extraction.UNREADABLE_PDF", Map.of())));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 FAILED sha=- code=pdf.extraction.UNREADABLE_PDF params=-");
    }

    @Test
    void unsupportedLinesShowTheReason() {
        ImportReport report = new ImportReport(List.of(
                new FileImportResult.Unsupported(Optional.of(SHA_UNSUPPORTED), UnsupportedReason.NO_PARSER),
                new FileImportResult.Unsupported(Optional.empty(), UnsupportedReason.NOT_A_PDF)));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 UNSUPPORTED sha=0f0f0f0f0f0f reason=NO_PARSER",
                "#2 UNSUPPORTED sha=- reason=NOT_A_PDF");
    }

    @Test
    void filesAreNumberedByTheirPositionInTheRun() {
        ImportReport report = new ImportReport(List.of(
                new FileImportResult.AlreadyImported(SHA_ALREADY),
                new FileImportResult.Unsupported(Optional.empty(), UnsupportedReason.NOT_A_PDF),
                new FileImportResult.AlreadyImported(SHA_IMPORTED)));

        assertThat(ImportReportFormatter.formatFiles(report)).extracting(line -> line.substring(0, line.indexOf(' ')))
                .containsExactly("#1", "#2", "#3");
    }

    @Test
    void totalsCountEachOutcome() {
        ImportReport report = new ImportReport(List.of(
                new FileImportResult.Imported(SHA_IMPORTED, "bancolombia-savings", SAVINGS,
                        new StatementPeriod(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)), 1, 0, List.of()),
                new FileImportResult.AlreadyImported(SHA_ALREADY),
                new FileImportResult.AlreadyImported(SHA_ALREADY),
                new FileImportResult.Failed(Optional.of(SHA_FAILED), "pdf.extraction.WRONG_PASSWORD", Map.of()),
                new FileImportResult.Unsupported(Optional.empty(), UnsupportedReason.NOT_A_PDF),
                new FileImportResult.Unsupported(Optional.of(SHA_UNSUPPORTED), UnsupportedReason.NO_PARSER)));

        assertThat(ImportReportFormatter.formatTotals(report)).containsExactly(
                "Totals: files=6 imported=1 alreadyImported=2 failed=1 unsupported=2");
    }

    @Test
    void emptyRunHasNoFileLinesAndZeroTotals() {
        ImportReport empty = new ImportReport(List.of());

        assertThat(ImportReportFormatter.formatFiles(empty)).isEmpty();
        assertThat(ImportReportFormatter.formatTotals(empty))
                .containsExactly("Totals: files=0 imported=0 alreadyImported=0 failed=0 unsupported=0");
    }

    @Test
    void emptyCoverageReportShowsZeroAccountsAndZeroRejected() {
        assertThat(ImportReportFormatter.formatCoverage(new CoverageReport(List.of(), List.of()))).containsExactly(
                "Coverage: accounts=0",
                "Rejected documents: 0");
    }

    @Test
    void coverageShowsRangesGapsCoveredUntilAndBreaks() {
        Account nu = Account.identify(new Institution("nu"), AccountKind.SAVINGS, "1122334455");
        AccountCoverage coverage = new AccountCoverage(
                UUID.nameUUIDFromBytes("synthetic-account".getBytes()),
                nu,
                Currency.getInstance("COP"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 6, 30),
                List.of(
                        new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31)),
                        new DateRange(LocalDate.of(2026, 4, 15), LocalDate.of(2026, 6, 30))),
                List.of(new DateRange(LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 14))),
                List.of(),
                List.of(new BalanceBreak(
                        UUID.nameUUIDFromBytes("previous".getBytes()),
                        UUID.nameUUIDFromBytes("next".getBytes()),
                        LocalDate.of(2026, 3, 31),
                        LocalDate.of(2026, 4, 1),
                        Money.of("1000.00", "COP"),
                        Money.of("1200.00", "COP"))));

        assertThat(ImportReportFormatter.formatCoverage(new CoverageReport(List.of(coverage), List.of())))
                .containsExactly(
                        "Coverage: accounts=1",
                        "Account nu ****4455",
                        "  currency: COP",
                        "  documents: 0",
                        "  covered: 2026-01-01..2026-03-31, 2026-04-15..2026-06-30",
                        "  gaps: 2026-04-01..2026-04-14",
                        "  coveredUntil: 2026-06-30",
                        "  balanceBreaks: 2026-03-31 -> 2026-04-01",
                        "Rejected documents: 0");
    }

    @Test
    void coverageWithoutGapsOrBreaksShowsDashes() {
        Account nu = Account.identify(new Institution("nu"), AccountKind.SAVINGS, "1122334455");
        AccountCoverage coverage = new AccountCoverage(
                UUID.nameUUIDFromBytes("synthetic-account".getBytes()),
                nu,
                Currency.getInstance("COP"),
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 1, 31),
                List.of(new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))),
                List.of(),
                List.of(),
                List.of());

        assertThat(ImportReportFormatter.formatCoverage(new CoverageReport(List.of(coverage), List.of())))
                .contains("  gaps: -", "  balanceBreaks: -");
    }

    @Test
    void rejectedDocumentsAreCountedByCodeInAlphabeticalOrder() {
        List<DocumentOverview> rejected = List.of(
                new DocumentOverview(UUID.nameUUIDFromBytes("a".getBytes()), SHA_FAILED, DocumentStatus.FAILED,
                        "statement.NOT_RECONCILED", Map.of()),
                new DocumentOverview(UUID.nameUUIDFromBytes("b".getBytes()), SHA_UNSUPPORTED,
                        DocumentStatus.UNSUPPORTED, "statement.NO_PARSER", Map.of()),
                new DocumentOverview(UUID.nameUUIDFromBytes("c".getBytes()), SHA_ALREADY, DocumentStatus.FAILED,
                        "pdf.extraction.WRONG_PASSWORD", Map.of()),
                new DocumentOverview(UUID.nameUUIDFromBytes("d".getBytes()), SHA_IMPORTED, DocumentStatus.FAILED,
                        "pdf.extraction.WRONG_PASSWORD", Map.of()));

        assertThat(ImportReportFormatter.formatCoverage(new CoverageReport(List.of(), rejected))).containsExactly(
                "Coverage: accounts=0",
                "Rejected documents: 4",
                "  pdf.extraction.WRONG_PASSWORD: 2",
                "  statement.NOT_RECONCILED: 1",
                "  statement.NO_PARSER: 1");
    }

    @Test
    void longDigitRunsInCodesAreMaskedInTheCoverageSummary() {
        List<DocumentOverview> rejected = List.of(new DocumentOverview(
                UUID.nameUUIDFromBytes("e".getBytes()), SHA_FAILED, DocumentStatus.FAILED,
                "parse.ROW_4455667788", Map.of()));

        assertThat(ImportReportFormatter.formatCoverage(new CoverageReport(List.of(), rejected)))
                .contains("  parse.ROW_*****: 1");
    }

    @Test
    void maskReplacesRunsOfFiveOrMoreDigitsOnly() {
        assertThat(ImportReportFormatter.mask("12345")).isEqualTo("*****");
        assertThat(ImportReportFormatter.mask("1234")).isEqualTo("1234");
        assertThat(ImportReportFormatter.mask("ab 123456 cd 9876543210")).isEqualTo("ab ***** cd *****");
        assertThat(ImportReportFormatter.mask("")).isEmpty();
    }

    @Test
    void maskKeepsSeparatedAmountsAndDatesReadable() {
        assertThat(ImportReportFormatter.mask("7,654,321.09")).isEqualTo("7,654,321.09");
        assertThat(ImportReportFormatter.mask("2026-03-31")).isEqualTo("2026-03-31");
    }

    @Test
    void parametersAreMaskedInKeysAndValues() {
        ImportReport report = new ImportReport(List.of(new FileImportResult.Failed(
                Optional.of(SHA_FAILED), "parse.BAD_ROW",
                Map.of("row99999", "1234567", "page", "2"))));

        assertThat(ImportReportFormatter.formatFiles(report)).containsExactly(
                "#1 FAILED sha=fedcba987654 code=parse.BAD_ROW params=page=2,row*****=*****");
    }

    @Test
    void outputNeverCarriesFileNamesOrPaths() {
        ImportReport report = new ImportReport(List.of(
                new FileImportResult.AlreadyImported(SHA_ALREADY),
                new FileImportResult.Unsupported(Optional.empty(), UnsupportedReason.NOT_A_PDF),
                new FileImportResult.Failed(Optional.of(SHA_FAILED), "pdf.extraction.UNREADABLE_PDF", Map.of())));

        List<String> lines = ImportReportFormatter.formatFiles(report);

        assertThat(String.join("\n", lines))
                .doesNotContain(".pdf")
                .doesNotContain("/")
                .doesNotContain("\\");
    }

    /** One ledger of the account nu in the given currency, covering January 2026 with no gaps. */
    private static AccountCoverage january(String currency) {
        Account nu = Account.identify(new Institution("nu"), AccountKind.SAVINGS, "1122334455");
        return new AccountCoverage(UUID.nameUUIDFromBytes("synthetic-account".getBytes()), nu,
                Currency.getInstance(currency), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                List.of(new DateRange(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31))), List.of(), List.of(),
                List.of());
    }

    @Test
    void eachCurrencyLedgerOfAnAccountPrintsItsOwnCurrencyLineAfterItsHeader() {
        List<String> lines = ImportReportFormatter.formatCoverage(
                new CoverageReport(List.of(january("COP"), january("USD")), List.of()));

        int first = lines.indexOf("Account nu ****4455");
        int second = lines.lastIndexOf("Account nu ****4455");
        assertThat(first).isNotEqualTo(second);
        assertThat(lines.get(first + 1)).isEqualTo("  currency: COP");
        assertThat(lines.get(second + 1)).isEqualTo("  currency: USD");
    }
}
