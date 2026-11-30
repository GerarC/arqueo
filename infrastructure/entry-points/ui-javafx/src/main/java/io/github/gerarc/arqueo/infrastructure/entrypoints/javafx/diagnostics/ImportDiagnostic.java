package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportDiagnosticConstants.CLASSIFICATION_OPTION;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportDiagnosticConstants.DB_OPTION;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportDiagnosticConstants.PROMPT_OPTION;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportDiagnosticConstants.SUMMARY_OPTION;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.diagnostics.utils.constants.ImportDiagnosticConstants.SUMMARY_TOP_SHOWN;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.analytics.model.RankedMovement;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.importing.model.ImportReport;
import io.github.gerarc.arqueo.domain.importing.model.ImportRequest;
import io.github.gerarc.arqueo.domain.transfer.model.TransferDetectionResult;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.ConsolePasswordPrompter;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.PasswordPrompter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.AppDataDirectory;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.UUID;

/**
 * Development diagnostic (phase 4): imports PDFs into the local database and prints what happened, then the
 * coverage report. It never prints file names, paths, descriptions or amounts (files are shown by position).
 *
 * <pre>gradlew :infrastructure:entry-points:ui-javafx:importDiagnostic --args="[--db file] [--prompt] path..."</pre>
 *
 * Passwords come from {@code FINANCIAL_PDF_PASSWORD}; only with {@code --prompt} is the user asked, otherwise a
 * missing or wrong password makes the file FAILED. Exit codes: 0 ok, 1 usage, 2 unexpected failure.
 */
public final class ImportDiagnostic {

    private ImportDiagnostic() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        System.exit(run(args, out, err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        Path database = null;
        boolean prompt = false;
        boolean classification = false;
        Currency summaryCurrency = null;
        List<Path> sources = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if (DB_OPTION.equals(arg)) {
                if (i + 1 >= args.length) {
                    return usage(err);
                }
                database = Path.of(args[++i]);
            } else if (SUMMARY_OPTION.equals(arg)) {
                if (i + 1 >= args.length) {
                    return usage(err);
                }
                try {
                    summaryCurrency = Currency.getInstance(args[++i]);
                } catch (IllegalArgumentException e) {
                    return usage(err);
                }
            } else if (PROMPT_OPTION.equals(arg)) {
                prompt = true;
            } else if (CLASSIFICATION_OPTION.equals(arg)) {
                classification = true;
            } else if (arg.startsWith("--")) {
                return usage(err);
            } else {
                sources.add(Path.of(arg));
            }
        }
        if (sources.isEmpty()) {
            return usage(err);
        }

        try {
            PasswordPrompter prompter = prompt ? new ConsolePasswordPrompter() : file -> Optional.empty();
            PdfPasswordProvider passwords = ChainedPdfPasswordProvider.fromEnvironment(prompter);
            ArqueoComposition app = new ArqueoComposition(
                    database != null ? database : AppDataDirectory.forCurrentSystem(), passwords);

            ImportReport report = app.importStatements().importStatements(new ImportRequest(sources));
            ImportReportFormatter.formatFiles(report).forEach(out::println);
            ImportReportFormatter.formatTotals(report).forEach(out::println);
            CoverageReport coverage = app.coverage().getCoverageReport();
            ImportReportFormatter.formatCoverage(coverage).forEach(out::println);

            TransferDetectionResult transfers = app.detectInternalTransfers().detectInternalTransfers();
            Map<UUID, Account> accounts = new HashMap<>();
            coverage.accounts().forEach(entry -> accounts.put(entry.accountId(), entry.account()));
            ImportReportFormatter.formatTransfers(transfers,
                    app.listInternalTransfers().listInternalTransfers(OptionalInt.empty()), accounts)
                    .forEach(out::println);
            if (classification) {
                ApplyResult applied = app.applyClassificationRules().applyClassificationRules();
                printClassification(applied, app.getClassificationSummary().getClassificationSummary(),
                        app.listCategories().listCategories(), out);
            }
            if (summaryCurrency != null) {
                SummaryReport summary = app.summaryReport().getSummaryReport(new SummaryQuery(summaryCurrency,
                        new DateRange(LocalDate.of(1900, 1, 1), LocalDate.of(9999, 12, 31))));
                printSummary(summary, out);
            }
            return 0;
        } catch (RuntimeException e) {
            // Only the type: messages may carry paths.
            err.println("Unexpected failure: " + e.getClass().getSimpleName());
            return 2;
        }
    }

    /** Prints counts only: movements per effective type and per category (no descriptions, no amounts). */
    private static void printClassification(ApplyResult applied, ClassificationSummary summary,
            List<Category> categories, PrintStream out) {
        out.println("Classification: rules matched=" + applied.matched() + " written=" + applied.written()
                + " cleared=" + applied.cleared());
        Map<String, Long> byType = new TreeMap<>();
        summary.byType().forEach((type, count) -> byType.put(type.name(), count));
        byType.forEach((type, count) -> out.println("  type " + type + " = " + count));
        Map<UUID, String> labels = new HashMap<>();
        int custom = 0;
        for (Category category : categories) {
            labels.put(category.id(), category.key().orElse("custom-" + (++custom)));
        }
        Map<String, Long> byCategory = new TreeMap<>();
        summary.byCategory().forEach((id, count) -> byCategory.put(labels.getOrDefault(id, "unknown"), count));
        byCategory.forEach((label, count) -> out.println("  category " + label + " = " + count));
        out.println("  category (none) = " + summary.uncategorised());
    }

    /** Prints the summary figures only: no descriptions, no account ids. */
    private static void printSummary(SummaryReport s, PrintStream out) {
        out.println("Summary " + s.currency().getCurrencyCode());
        out.println("  income=" + s.totals().income().amount() + " expense=" + s.totals().expense().amount()
                + " net=" + s.totals().net().amount());
        out.println("  months=" + s.monthly().size() + " days=" + s.daily().size()
                + " internalCount=" + s.internalCount());
        s.volumeByKind().forEach(v -> out.println("  " + v.kind() + " count=" + v.count()
                + " volume=" + v.volume().amount()));
        printTop("topOutflows", s.topOutflows(), out);
        printTop("topInflows", s.topInflows(), out);
    }

    private static void printTop(String title, List<RankedMovement> rows, PrintStream out) {
        out.println("  " + title);
        rows.stream().limit(SUMMARY_TOP_SHOWN)
                .forEach(r -> out.println("    " + r.date() + " " + r.amount().amount()));
    }

    private static int usage(PrintStream err) {
        err.println("Usage: [--db <file>] [--prompt] <path>...");
        return 1;
    }
}
