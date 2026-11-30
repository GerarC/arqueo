package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportReportFormatterConstants.LONG_DIGIT_RUN;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportReportFormatterConstants.MASK;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportReportFormatterConstants.NONE;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportReportFormatterConstants.SHA_PREFIX_LENGTH;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.coverage.model.AccountCoverage;
import io.github.gerarc.arqueo.domain.coverage.model.BalanceBreak;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.importing.model.AlreadyImported;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.DocumentOverview;
import io.github.gerarc.arqueo.domain.importing.model.Failed;
import io.github.gerarc.arqueo.domain.importing.model.FileImportResult;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.Imported;
import io.github.gerarc.arqueo.domain.importing.model.Unsupported;
import io.github.gerarc.arqueo.domain.transfer.model.InternalTransferView;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Formats an import run and the coverage report for a terminal. Pure functions: no printing.
 *
 * <p>It never shows file names or paths (files are identified by their position), descriptions or amounts.
 * Every free-text value (codes, parameters, parser ids) has runs of five or more digits masked as a second
 * line of defence against personal identifiers.
 */
public final class ImportReportFormatter {

    private ImportReportFormatter() {
    }

    /** One line per file considered, identified by its position (#1, #2, ...). */
    public static List<String> formatFiles(ImportReport report) {
        List<String> lines = new ArrayList<>();
        int position = 1;
        for (FileImportResult result : report.results()) {
            lines.add("#" + position + " " + formatResult(result));
            position++;
        }
        return lines;
    }

    /** The totals line of the run. */
    public static List<String> formatTotals(ImportReport report) {
        return List.of("Totals: files=" + report.results().size()
                + " imported=" + report.importedCount()
                + " alreadyImported=" + report.alreadyImportedCount()
                + " failed=" + report.failedCount()
                + " unsupported=" + report.unsupportedCount());
    }

    /**
     * Internal transfers: the run counts and, per active match, the two account labels, the date and the
     * currency (never amounts or descriptions).
     */
    public static List<String> formatTransfers(TransferDetectionResult result, List<InternalTransferView> active,
            Map<UUID, Account> accounts) {
        List<String> lines = new ArrayList<>();
        lines.add("Internal transfers: created=" + result.created() + " active=" + result.active());
        for (InternalTransferView transfer : active) {
            lines.add("Transfer " + accountLabel(accounts, transfer.outflow().accountId()) + " -> "
                    + accountLabel(accounts, transfer.inflow().accountId())
                    + " date=" + transfer.outflow().date()
                    + " currency=" + transfer.outflow().amount().currency().getCurrencyCode());
        }
        return lines;
    }

    private static String accountLabel(Map<UUID, Account> accounts, UUID accountId) {
        Account account = accounts.get(accountId);
        return account == null ? NONE : label(account);
    }

    /** Coverage per account (ranges, gaps, balance breaks as dates only) and rejected documents by code. */
    public static List<String> formatCoverage(CoverageReport coverage) {
        List<String> lines = new ArrayList<>();
        lines.add("Coverage: accounts=" + coverage.accounts().size());
        for (AccountCoverage account : coverage.accounts()) {
            lines.add("Account " + label(account.account()));
            lines.add("  currency: " + account.currency().getCurrencyCode());
            lines.add("  documents: " + account.documents().size());
            lines.add("  covered: " + ranges(account.covered()));
            lines.add("  gaps: " + ranges(account.gaps()));
            lines.add("  coveredUntil: " + account.coveredUntil());
            lines.add("  balanceBreaks: " + breaks(account.balanceBreaks()));
        }
        lines.add("Rejected documents: " + coverage.rejectedDocuments().size());
        Map<String, Integer> byCode = new TreeMap<>();
        for (DocumentOverview rejected : coverage.rejectedDocuments()) {
            byCode.merge(mask(rejected.code()), 1, Integer::sum);
        }
        byCode.forEach((code, count) -> lines.add("  " + code + ": " + count));
        return lines;
    }

    /** Replaces every run of five or more digits with a mask. */
    public static String mask(String text) {
        return LONG_DIGIT_RUN.matcher(text).replaceAll(MASK);
    }

    private static String formatResult(FileImportResult result) {
        return switch (result) {
            case Imported imported -> "IMPORTED sha=" + sha(Optional.of(imported.sha256()))
                    + " parser=" + mask(imported.parserId())
                    + " account=" + label(imported.account())
                    + " period=" + imported.period().from() + ".." + imported.period().to()
                    + " newMovements=" + imported.newMovements()
                    + " matchedMovements=" + imported.matchedMovements()
                    + " warnings=" + warnings(imported.issues());
            case AlreadyImported already ->
                    "ALREADY_IMPORTED sha=" + sha(Optional.of(already.sha256()));
            case Failed failed -> "FAILED sha=" + sha(failed.sha256())
                    + " code=" + mask(failed.code())
                    + " params=" + params(failed.params());
            case Unsupported unsupported -> "UNSUPPORTED sha=" + sha(unsupported.sha256())
                    + " reason=" + unsupported.reason();
        };
    }

    private static String sha(Optional<String> sha256) {
        return sha256.map(value -> value.substring(0, Math.min(SHA_PREFIX_LENGTH, value.length()))).orElse(NONE);
    }

    private static String label(Account account) {
        return mask(account.institution().code()) + " ****" + account.last4();
    }

    private static String warnings(List<DocumentIssue> issues) {
        List<String> codes = issues.stream().map(issue -> mask(issue.code())).toList();
        return codes.isEmpty() ? NONE : String.join(",", codes);
    }

    private static String params(Map<String, String> params) {
        if (params.isEmpty()) {
            return NONE;
        }
        return new TreeMap<>(params).entrySet().stream()
                .map(entry -> mask(entry.getKey()) + "=" + mask(entry.getValue()))
                .collect(Collectors.joining(","));
    }

    private static String ranges(List<DateRange> ranges) {
        if (ranges.isEmpty()) {
            return NONE;
        }
        return ranges.stream().map(range -> range.from() + ".." + range.to()).collect(Collectors.joining(", "));
    }

    private static String breaks(List<BalanceBreak> breaks) {
        if (breaks.isEmpty()) {
            return NONE;
        }
        return breaks.stream()
                .map(brk -> brk.previousTo() + " -> " + brk.nextFrom())
                .collect(Collectors.joining(", "));
    }
}
