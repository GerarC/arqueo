package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.utils.MovementKeys;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Currency;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Invented data for the persistence tests. Institution, account numbers, descriptions and amounts are made up;
 * nothing here comes from a real statement.
 */
public final class SyntheticData {

    public static final String PARSER_ID = "synthetic-savings-v1";
    public static final Institution INSTITUTION = new Institution("EJEMPLO-BANCO");
    public static final String ACCOUNT_NUMBER = "900011112222";
    public static final String OTHER_ACCOUNT_NUMBER = "900033334444";
    public static final Instant AT = Instant.parse("2026-03-20T12:00:00Z");
    public static final String OPENING_BALANCE = "500000.00";

    private static final Currency COP = Currency.getInstance("COP");

    private SyntheticData() {
    }

    public static SqliteDatabase openDatabase(Path directory) {
        return SqliteDatabase.open(directory.resolve("arqueo.db"));
    }

    /** A fresh folder under {@code build/test-databases} for one test. Git-ignored and removed by gradlew clean. */
    public static Path newWorkingDirectory() {
        try {
            Path root = Path.of("build", "test-databases");
            Files.createDirectories(root);
            return Files.createTempDirectory(root, "case-");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Best-effort removal after a test. On Windows a file can stay locked for a moment after its connection closes,
     * so a failed delete is ignored: the folder lives under build/ and never fails a test.
     */
    public static void removeWorkingDirectory(Path directory) {
        try (Stream<Path> paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder()).forEach(SyntheticData::deleteQuietly);
        } catch (IOException ignored) {
            // Nothing to remove, or still locked by Windows: both are acceptable for a build-folder scratch area.
        }
    }

    private static void deleteQuietly(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Locked for a moment by Windows; see removeWorkingDirectory.
        }
    }

    public static Account account() {
        return Account.identify(INSTITUTION, AccountKind.SAVINGS, ACCOUNT_NUMBER);
    }

    public static Account otherAccount() {
        return Account.identify(INSTITUTION, AccountKind.SAVINGS, OTHER_ACCOUNT_NUMBER);
    }

    public static Money cop(String amount) {
        return Money.of(amount, COP.getCurrencyCode());
    }

    public static String sha256Of(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static Transaction transaction(
            String sha, LocalDate date, String amount, String description, TransactionType type,
            String balanceAfter, int page, int line) {
        return new Transaction(
                date,
                cop(amount),
                description,
                type,
                Optional.empty(),
                Optional.ofNullable(balanceAfter).map(SyntheticData::cop),
                new SourceRef(sha, page, line));
    }

    /** Totals computed from the transactions; every optional component is absent. */
    public static AccountStatementSummary summaryOf(String sha, List<Transaction> transactions) {
        BigDecimal credits = BigDecimal.ZERO;
        BigDecimal debits = BigDecimal.ZERO;
        for (Transaction transaction : transactions) {
            BigDecimal amount = transaction.amount().amount();
            if (amount.signum() > 0) {
                credits = credits.add(amount);
            } else {
                debits = debits.subtract(amount);
            }
        }
        return new AccountStatementSummary(
                new SourcedMoney(cop(credits.toPlainString()), new SourceRef(sha, 1, 30)),
                new SourcedMoney(cop(debits.toPlainString()), new SourceRef(sha, 1, 31)),
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty());
    }

    /** A reconciled statement whose closing balance is the opening balance plus the transactions. */
    public static AccountStatement statement(
            String sha, Account account, StatementPeriod period, List<Transaction> transactions,
            AccountStatementSummary summary) {
        BigDecimal closing = new BigDecimal(OPENING_BALANCE);
        for (Transaction transaction : transactions) {
            closing = closing.add(transaction.amount().amount());
        }
        return new AccountStatement(
                sha,
                account,
                period,
                new SourcedMoney(cop(OPENING_BALANCE), new SourceRef(sha, 1, 4)),
                new SourcedMoney(cop(closing.toPlainString()), new SourceRef(sha, 2, 40)),
                transactions,
                summary,
                ReconciliationStatus.RECONCILED);
    }

    public static AccountStatement statement(
            String sha, Account account, StatementPeriod period, List<Transaction> transactions) {
        return statement(sha, account, period, transactions, summaryOf(sha, transactions));
    }

    public static DocumentImport importOf(String sha, AccountStatement statement) {
        return importOf(sha, statement, List.of());
    }

    public static DocumentImport importOf(String sha, AccountStatement statement, List<DocumentIssue> issues) {
        return importOf(sha, List.of(statement), issues);
    }

    /** A document with one statement per currency section; the ordinal of each statement is its position. */
    public static DocumentImport importOf(String sha, List<? extends Statement> statements,
            List<DocumentIssue> issues) {
        List<ImportedStatement> imported = new ArrayList<>();
        for (int ordinal = 0; ordinal < statements.size(); ordinal++) {
            Statement statement = statements.get(ordinal);
            imported.add(new ImportedStatement(ordinal, statement, MovementKeys.of(statement.transactions())));
        }
        return new DocumentImport(FactIds.document(sha), sha, PARSER_ID, imported, issues, AT);
    }
}
