package io.github.gerarc.arqueo.tools.diagnostics;

import io.github.gerarc.arqueo.application.extraction.usecase.OpenProtectedDocumentUseCase;
import io.github.gerarc.arqueo.application.statement.service.StatementParserRegistry;
import io.github.gerarc.arqueo.application.statement.service.impl.DefaultStatementParserRegistry;
import io.github.gerarc.arqueo.domain.extraction.exception.PdfExtractionException;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfPasswordProvider;
import io.github.gerarc.arqueo.domain.extraction.spi.PdfTextExtractor;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pdfbox.extraction.adapter.PdfBoxTextExtractor;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.adapter.ChainedPdfPasswordProvider;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.secrets.pdfpassword.utils.helpers.ConsolePasswordPrompter;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.composition.ArqueoComposition;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/**
 * Development diagnostic (phase 2): extracts a real PDF, lets the registry pick the parser strategy, parses it
 * and prints what came out. It never prints descriptions or personal data: only the parser, period, the last
 * digits of the account, balances, counts and the reconciliation outcome.
 *
 * <pre>gradlew :tools:diagnostics:statementDiagnostic --args="file.pdf"</pre>
 *
 * The password comes from the {@code FINANCIAL_PDF_PASSWORD} environment variable (or is asked on a terminal).
 */
public final class StatementDiagnostic {

    private StatementDiagnostic() {
    }

    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(System.err, true, StandardCharsets.UTF_8);
        if (args.length != 1) {
            err.println("Usage: <file.pdf>");
            System.exit(1);
            return;
        }

        // Composition: the strategies are listed here and nowhere else.
        StatementParserRegistry registry = ArqueoComposition.parserRegistry();
        PdfTextExtractor extractor = new PdfBoxTextExtractor();
        PdfPasswordProvider passwords = ChainedPdfPasswordProvider.fromEnvironment(new ConsolePasswordPrompter());

        ExtractedDocument document;
        try {
            document = new OpenProtectedDocumentUseCase(extractor, passwords).openProtectedDocument(Path.of(args[0]));
        } catch (PdfExtractionException e) {
            err.println("Extraction failed: " + e.getMessage());
            System.exit(2);
            return;
        }

        try {
            StatementParser parser = registry.select(document);
            List<Statement> parsed = parser.parse(document);
            out.println("parser: " + parser.id() + ", statements: " + parsed.size());
            for (Statement statement : parsed) {
                print(out, statement);
            }
        } catch (DomainException e) {
            // Domain exceptions carry only a code and parameters (page, line, amounts): no personal text.
            err.println("FAILED: " + e.getMessage());
            System.exit(3);
        }
    }

    private static void print(PrintStream out, Statement parsed) {
        out.println("file sha256: " + parsed.fileSha256().substring(0, 12) + "...");
    if (parsed instanceof AccountStatement statement) {
            out.println("institution: " + statement.institution().code() + ", account: " + statement.account().kind()
                    + " ****" + statement.account().last4());
            out.println("period: " + statement.period().from() + " .. " + statement.period().to());
            out.println("opening balance: " + money(statement.openingBalance()));
            out.println("closing balance: " + money(statement.closingBalance()));
            out.println("total credits:   " + money(statement.summary().totalCredits()));
            out.println("total debits:    " + money(statement.summary().totalDebits()));
            statement.facts().forEach(fact -> out.println(fact.kind() + " " + fact.detail() + ": " + money(fact.value())));
            BigDecimal credits = BigDecimal.ZERO;
            BigDecimal debits = BigDecimal.ZERO;
            for (Transaction transaction : statement.transactions()) {
                if (transaction.amount().signum() > 0) {
                    credits = credits.add(transaction.amount().amount());
                } else {
                    debits = debits.add(transaction.amount().amount().negate());
                }
            }
            long firstPage = statement.transactions().stream().mapToInt(t -> t.source().page()).min().orElse(0);
            long lastPage = statement.transactions().stream().mapToInt(t -> t.source().page()).max().orElse(0);
            out.println("movements: " + statement.transactions().size() + " (pages " + firstPage + " to " + lastPage
                    + "), sum of credits " + credits.toPlainString() + ", sum of debits " + debits.toPlainString());
            out.println("reconciliation: " + statement.reconciliation());
        } else if (parsed instanceof CardStatement statement) {
            printCard(out, statement);
        } else if (parsed instanceof FundStatement statement) {
            printFund(out, statement);
        } else if (parsed instanceof PortfolioSnapshot statement) {
            printPortfolio(out, statement);
        } else {
            out.println("document kind: " + parsed.getClass().getSimpleName());
        }
    }

    /** Card statements: counts, figure names and amounts, never descriptions or the card number. */
    private static void printCard(PrintStream out, CardStatement statement) {
        out.println("institution: " + statement.institution().code() + ", account: " + statement.account().kind()
                + " ****" + statement.account().last4());
        out.println("period: " + statement.period().from() + " .. " + statement.period().to());
        out.println("opening balance (derived): " + money(statement.openingBalance()));
        out.println("closing balance: " + money(statement.closingBalance()));
        statement.figures().forEach((figure, value) -> out.println(figure + ": " + money(value)));
        statement.facts().forEach(fact -> out.println(fact.kind() + " " + fact.detail() + ": " + money(fact.value())));
        long firstPage = statement.transactions().stream().mapToInt(t -> t.source().page()).min().orElse(0);
        long lastPage = statement.transactions().stream().mapToInt(t -> t.source().page()).max().orElse(0);
        out.println("movements: " + statement.transactions().size() + " (pages " + firstPage + " to " + lastPage
                + ")");
        out.println("reconciliation: " + statement.reconciliation());
    }

    /** Fund statements: balances, units, figures and percentages, never descriptions or the investment number. */
    private static void printFund(PrintStream out, FundStatement statement) {
        out.println("institution: " + statement.institution().code() + ", account: " + statement.account().kind()
                + " ****" + statement.account().last4());
        out.println("period: " + statement.period().from() + " .. " + statement.period().to());
        out.println("opening balance: " + money(statement.openingBalance()));
        out.println("closing balance: " + money(statement.closingBalance()));
        out.println("opening units: " + decimal(statement.openingUnits()));
        out.println("closing units: " + decimal(statement.closingUnits()));
        out.println("unit value: " + decimal(statement.unitValue()));
        statement.figures().forEach((figure, value) -> out.println(figure + ": " + money(value)));
        statement.facts().forEach(fact -> out.println(fact.kind() + " " + fact.detail() + ": " + money(fact.value())));
        statement.netReturnPercent().ifPresent(value -> out.println("net return percent: " + decimal(value)));
        statement.annualFeePercent().ifPresent(value -> out.println("annual fee percent: " + decimal(value)));
        out.println("movements: " + statement.transactions().size());
        out.println("reconciliation: " + statement.reconciliation());
    }

    /** Portfolio snapshots: figures and the number of positions per kind, never the labels of the positions. */
    private static void printPortfolio(PrintStream out, PortfolioSnapshot statement) {
        out.println("institution: " + statement.institution().code() + ", account: " + statement.account().kind()
                + " ****" + statement.account().last4());
        out.println("as of: " + statement.asOf());
        out.println("period: " + statement.period().from() + " .. " + statement.period().to());
        statement.figures().forEach((figure, value) -> out.println(figure + ": " + money(value)));
        statement.facts().forEach(fact -> out.println(fact.kind() + " " + fact.detail() + ": " + money(fact.value())));
        for (PositionKind kind : PositionKind.values()) {
            long count = statement.positions().stream().filter(p -> p.kind() == kind).count();
            out.println("positions " + kind + ": " + count);
        }
        out.println("reconciliation: " + statement.reconciliation());
    }

    private static String decimal(SourcedDecimal figure) {
        return figure.value().toPlainString() + " (page " + figure.source().page() + ", line "
                + figure.source().line() + ")";
    }

    private static String money(SourcedMoney figure) {
        return figure.money().amount().toPlainString() + " " + figure.money().currency() + " (page "
                + figure.source().page() + ", line " + figure.source().line() + ")";
    }
}
