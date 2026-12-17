package io.github.gerarc.arqueo.tools.diagnostics;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.analytics.model.RankedMovement;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryReport;
import io.github.gerarc.arqueo.domain.classification.model.ApplyResult;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationSummary;
import io.github.gerarc.arqueo.domain.coverage.model.CoverageReport;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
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
import java.util.*;

import static io.github.gerarc.arqueo.tools.diagnostics.utils.constants.ImportDiagnosticConstants.*;

/**
 * Development diagnostic (phase 4): imports PDFs into the local database and prints what happened, then the
 * coverage report. It never prints file names, paths, descriptions or amounts (files are shown by position).
 *
 * <pre>gradlew :tools:diagnostics:importDiagnostic --args="[--db file] [--prompt] path..."</pre>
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
        boolean portfolio = false;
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
            } else if (PORTFOLIO_OPTION.equals(arg)) {
                portfolio = true;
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

            ImportReport report = app.service(io.github.gerarc.arqueo.domain.importing.api.ImportStatementsServicePort.class).importStatements(new ImportRequest(sources));
            ImportReportFormatter.formatFiles(report).forEach(out::println);
            ImportReportFormatter.formatTotals(report).forEach(out::println);
            CoverageReport coverage = app.service(io.github.gerarc.arqueo.domain.coverage.api.GetCoverageReportServicePort.class).getCoverageReport();
            ImportReportFormatter.formatCoverage(coverage).forEach(out::println);

            TransferDetectionResult transfers = app.service(io.github.gerarc.arqueo.domain.transfer.api.DetectInternalTransfersServicePort.class).detectInternalTransfers();
            Map<UUID, Account> accounts = new HashMap<>();
            coverage.accounts().forEach(entry -> accounts.put(entry.accountId(), entry.account()));
            ImportReportFormatter.formatTransfers(transfers,
                    app.service(io.github.gerarc.arqueo.domain.transfer.api.ListInternalTransfersServicePort.class).listInternalTransfers(OptionalInt.empty()), accounts)
                    .forEach(out::println);
            if (classification) {
                ApplyResult applied = app.service(io.github.gerarc.arqueo.domain.classification.api.ApplyClassificationRulesServicePort.class).applyClassificationRules();
                printClassification(applied, app.service(io.github.gerarc.arqueo.domain.classification.api.GetClassificationSummaryServicePort.class).getClassificationSummary(),
                        app.service(io.github.gerarc.arqueo.domain.classification.api.ListCategoriesServicePort.class).listCategories(), out);
            }
            if (summaryCurrency != null) {
                SummaryReport summary = app.service(io.github.gerarc.arqueo.domain.analytics.api.GetSummaryReportServicePort.class).getSummaryReport(new SummaryQuery(summaryCurrency,
                        new DateRange(LocalDate.of(1900, 1, 1), LocalDate.of(9999, 12, 31))));
                printSummary(summary, out);
            }
            if (portfolio) {
                printPortfolio(app.service(io.github.gerarc.arqueo.domain.portfolio.api.GetPortfolioServicePort.class).getPortfolio(), out);
            }
            return 0;
        } catch (RuntimeException e) {
            // Only the type: messages may carry paths.
            err.println("Unexpected failure: " + e.getClass().getSimpleName());
            return 2;
        }
    }

    /** Prints the portfolio: the holdings, the totals and the history; tickers are public names. */
    private static void printPortfolio(java.util.Optional<io.github.gerarc.arqueo.domain.portfolio.model.Portfolio> portfolio,
            PrintStream out) {
        if (portfolio.isEmpty()) {
            out.println("Portfolio: none");
            return;
        }
        io.github.gerarc.arqueo.domain.portfolio.model.Portfolio p = portfolio.get();
        out.println("Portfolio as of " + p.asOf() + " (" + p.currency().getCurrencyCode() + "): total=" + p.total().amount()
                + " equity=" + p.equity().amount() + " funds=" + p.funds().amount() + " cash=" + p.cash().amount()
                + " equityGain=" + p.equityGain().map(g -> g.amount().toPlainString()).orElse("-")
                + " (" + p.equityGainPercent().map(java.math.BigDecimal::toPlainString).orElse("-") + " %)");
        p.holdings().forEach(h -> out.println("  " + h.kind() + " " + h.label() + " qty=" + h.quantity().orElse(null)
                + " cost=" + h.costPrice().map(m -> m.amount().toPlainString()).orElse("-")
                + " price=" + h.unitPrice().map(java.math.BigDecimal::toPlainString).orElse("-")
                + " value=" + h.value().amount() + " gain=" + h.gain().map(m -> m.amount().toPlainString()).orElse("-")
                + " (" + h.gainPercent().map(java.math.BigDecimal::toPlainString).orElse("-") + " %) share=" + h.share()));
        out.println("  history points: " + p.history().size() + " from " + p.history().getFirst().date() + " to "
                + p.history().getLast().date());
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
