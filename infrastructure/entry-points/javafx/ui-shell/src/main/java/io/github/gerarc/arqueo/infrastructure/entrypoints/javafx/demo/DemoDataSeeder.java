package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo;

import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.Map;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.importing.api.StoreDemoDocumentsServicePort;
import io.github.gerarc.arqueo.domain.importing.model.DemoDocuments;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.DocumentRejection;
import io.github.gerarc.arqueo.domain.importing.model.DocumentStatus;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.model.Plan;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.model.Row;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Supplier;

import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.utils.constants.DemoDataSeederConstants.CARD_PARSER_ID;
import static io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.demo.utils.constants.DemoDataSeederConstants.*;

/**
 * Builds invented data and stores it through the same write port as a real import, so the demo exercises the same read
 * path as real data. Everything here is synthetic: institutions' accounts, numbers, amounts and descriptions
 * are made up, and the random generator has a fixed seed so every demo looks the same.
 *
 * <p>The data shows on purpose: a statement crossing two years, gaps between statements, a balance that does
 * not chain, a statement that cannot be verified, a year not covered until 31 December, rows with and without
 * a balance, and two documents that were rejected.
 */
public final class DemoDataSeeder {

    private final StoreDemoDocumentsServicePort store;
    private final Supplier<Instant> clock;
    // S2245: seeded on purpose, so the demo data is the same every run; nothing here is a secret.
    @SuppressWarnings("java:S2245")
    private final Random random = new Random(SEED);
    private final List<DocumentImport> imported = new ArrayList<>();
    private final List<DocumentRejection> rejected = new ArrayList<>();
    private int documentCounter;

    public DemoDataSeeder(StoreDemoDocumentsServicePort store, Supplier<Instant> clock) {
        this.store = store;
        this.clock = clock;
    }

    /** Stores the demo accounts, statements and rejected documents. */
    public void seed() {
        Account savingsA = Account.identify(BANCOLOMBIA, AccountKind.SAVINGS, "DEMO000012211");
        Account savingsB = Account.identify(BANCOLOMBIA, AccountKind.SAVINGS, "DEMO000024455");
        Account nuAccount = Account.identify(NU, AccountKind.SAVINGS, "DEMO000039877");

        // Account A: a gap in 2024, a statement crossing 2024/2025, a balance break, 2026 ends in March.
        List<Plan> accountA = List.of(
                plan(savingsA, "2024-03-01", "2024-03-31", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2024-04-01", "2024-04-30", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2024-06-01", "2024-06-30", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2024-12-15", "2025-01-14", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2025-01-15", "2025-02-14", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2025-02-15", "2025-03-14", true, ReconciliationStatus.RECONCILED, 50_000),
                plan(savingsA, "2025-03-15", "2025-06-14", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2025-06-15", "2025-12-31", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsA, "2026-01-01", "2026-03-31", true, ReconciliationStatus.RECONCILED, 0));
        // Account B: one statement that cannot be verified, 2026 ends in February.
        List<Plan> accountB = List.of(
                plan(savingsB, "2024-01-01", "2024-06-30", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsB, "2024-07-01", "2024-12-31", false, ReconciliationStatus.UNVERIFIABLE, 0),
                plan(savingsB, "2025-01-01", "2025-06-30", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsB, "2025-07-01", "2025-12-31", true, ReconciliationStatus.RECONCILED, 0),
                plan(savingsB, "2026-01-01", "2026-02-28", true, ReconciliationStatus.RECONCILED, 0));
        // Account C: no balance on the rows, and a gap in autumn 2025.
        List<Plan> accountC = List.of(
                plan(nuAccount, "2025-02-01", "2025-04-30", false, ReconciliationStatus.RECONCILED, 0),
                plan(nuAccount, "2025-05-01", "2025-08-31", false, ReconciliationStatus.RECONCILED, 0),
                plan(nuAccount, "2025-11-01", "2026-01-31", false, ReconciliationStatus.RECONCILED, 0));

        for (List<Plan> chain : List.of(accountA, accountB, accountC)) {
            seedChain(chain);
        }
        seedCard();
        seedRejections();
        store.storeDemoDocuments(new DemoDocuments(imported, rejected));
    }

    /** A credit card of early 2026 with a charge that comes back every month, so cards and recurring have data. */
    private void seedCard() {
        Account card = Account.identify(BANCOLOMBIA, AccountKind.CREDIT_CARD, "DEMO000046633");
        long previous = 0;
        for (int month = 1; month <= 3; month++) {
            previous = storeCard(card, YearMonth.of(2026, month), previous);
        }
    }

    /** Stores one month of the card, which pays the month before in full, and returns what it asks for. */
    private long storeCard(Account card, YearMonth month, long previous) {
        String sha = sha256("demo-" + (++documentCounter));
        List<Row> rows = new ArrayList<>();
        if (previous > 0) {
            rows.add(new Row(month.atDay(3), previous, TransactionType.CARD_PAYMENT, "Pago Tarjeta Demo"));
        }
        rows.add(new Row(month.atDay(5), -38_900, TransactionType.PURCHASE, "Suscripcion Musica Demo"));
        rows.add(new Row(month.atDay(12), -round(60_000 + random.nextInt(200_000)), TransactionType.PURCHASE,
                "Compra Tienda Ejemplo"));
        rows.add(new Row(month.atDay(21), -round(30_000 + random.nextInt(90_000)), TransactionType.PURCHASE,
                "Compra Restaurante Muestra"));
        List<Transaction> transactions = new ArrayList<>();
        long total = 0;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            total -= row.type() == TransactionType.CARD_PAYMENT ? 0 : row.amount();
            transactions.add(new Transaction(row.date(), money(row.amount()), row.description(), row.type(),
                    Optional.empty(), Optional.empty(), new SourceRef(sha, 1, FIRST_ROW_LINE + i)));
        }
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.put(CardFigure.PREVIOUS_BALANCE, figure(sha, previous, 1));
        figures.put(CardFigure.TOTAL_PAYMENT, figure(sha, total, 2));
        figures.put(CardFigure.MINIMUM_PAYMENT, figure(sha, total / 1000 * 100, 3));
        figures.put(CardFigure.CREDIT_LIMIT, figure(sha, 4_000_000, 4));
        figures.put(CardFigure.AVAILABLE_CREDIT, figure(sha, 4_000_000 - total, 5));
        CardStatement statement = new CardStatement(sha, card,
                new StatementPeriod(month.atDay(1), month.atEndOfMonth()), figure(sha, -total, 6), transactions,
                figures, ReconciliationStatus.RECONCILED,
                List.of(new Fact(FactKind.TOTAL_PAYMENT, "", figure(sha, total, 2)),
                        new Fact(FactKind.MINIMUM_PAYMENT, "", figure(sha, total / 1000 * 100, 3)),
                        new Fact(FactKind.CREDIT_LIMIT, "", figure(sha, 4_000_000, 4)),
                        new Fact(FactKind.CREDIT_AVAILABLE, "", figure(sha, 4_000_000 - total, 5))),
                List.of(new Term(TermKind.DUE_DATE, "", month.plusMonths(1).atDay(16).toString(),
                        new SourceRef(sha, 1, 7))));
        imported.add(new DocumentImport(FactIds.document(sha), sha, CARD_PARSER_ID,
                List.of(new ImportedStatement(0, statement, MovementKey.listOf(transactions))), List.of(),
                clock.get()));
        return total;
    }

    private void seedChain(List<Plan> chain) {
        long previousClosing = 0;
        LocalDate previousTo = null;
        for (Plan plan : chain) {
            boolean adjacent = previousTo != null && previousTo.plusDays(1).equals(plan.from());
            long opening = adjacent ? previousClosing + plan.openingShift() : 1_500_000 + random.nextInt(2_500_000);
            previousClosing = store(plan, opening / 100 * 100);
            previousTo = plan.to();
        }
    }

    /** Builds and stores one statement and returns its closing balance. */
    private long store(Plan plan, long opening) {
        String sha = sha256("demo-" + (++documentCounter));
        List<Row> rows = generateRows(plan, opening);
        List<Transaction> transactions = new ArrayList<>();
        long running = opening;
        long credits = 0;
        long debits = 0;
        long interest = 0;
        long tax = 0;
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            running += row.amount();
            if (row.amount() > 0) {
                credits += row.amount();
            } else {
                debits -= row.amount();
            }
            if (row.type() == TransactionType.INTEREST) {
                interest += row.amount();
            }
            if (row.type() == TransactionType.FINANCIAL_TRANSACTION_TAX) {
                tax -= row.amount();
            }
            transactions.add(new Transaction(
                    row.date(), money(row.amount()), row.description(), row.type(), Optional.empty(),
                    plan.withBalances() ? Optional.of(money(running)) : Optional.empty(),
                    new SourceRef(sha, 1 + i / ROWS_PER_PAGE, FIRST_ROW_LINE + i % ROWS_PER_PAGE)));
        }
        AccountStatementSummary summary = new AccountStatementSummary(
                figure(sha, credits, 3), figure(sha, debits, 4));
        List<Fact> facts = new ArrayList<>();
        if (interest > 0) {
            facts.add(new Fact(FactKind.INTEREST_EARNED, "", figure(sha, interest, 5)));
        }
        if (tax > 0) {
            facts.add(new Fact(FactKind.TAX, "financial-transaction", figure(sha, -tax, 6)));
        }
        AccountStatement statement = new AccountStatement(
                sha, plan.account(), new StatementPeriod(plan.from(), plan.to()),
                figure(sha, opening, 1), figure(sha, running, 2), transactions, summary, plan.reconciliation(),
                facts);
        imported.add(new DocumentImport(
                FactIds.document(sha), sha, plan.parserId(),
                List.of(new ImportedStatement(0, statement, MovementKey.listOf(transactions))), List.of(),
                clock.get()));
        return running;
    }

    private List<Row> generateRows(Plan plan, long opening) {
        int count = 12 + random.nextInt(13);
        long days = ChronoUnit.DAYS.between(plan.from(), plan.to());
        List<Integer> offsets = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            offsets.add(random.nextInt((int) days + 1));
        }
        offsets.sort(Integer::compare);
        List<Row> rows = new ArrayList<>();
        long running = opening;
        for (int i = 0; i < count; i++) {
            LocalDate date = plan.from().plusDays(offsets.get(i));
            Row row = i == 0 && days > 20 ? payroll(date) : randomRow(date, running);
            running += row.amount();
            rows.add(row);
        }
        return rows;
    }

    private Row payroll(LocalDate date) {
        return new Row(date, 2_400_000 + round(random.nextInt(900_000)), TransactionType.PAYROLL_INCOME,
                "Abono Nomina Empresa Ejemplo");
    }

    private Row randomRow(LocalDate date, long balance) {
        int roll = random.nextInt(100);
        if (roll < 60) {
            return debit(date, balance, 15_000 + random.nextInt(335_000), TransactionType.PURCHASE,
                    pick("Compra Tienda Ejemplo", "Compra Supermercado Demo", "Pago Servicio Ficticio",
                            "Compra Restaurante Muestra"));
        }
        if (roll < 75) {
            return debit(date, balance, 50_000 + random.nextInt(550_000), TransactionType.THIRD_PARTY_TRANSFER,
                    pick("Transferencia Persona Ejemplo", "Pago Arriendo Demo"));
        }
        if (roll < 87) {
            return new Row(date, 100_000 + round(random.nextInt(800_000)), TransactionType.THIRD_PARTY_TRANSFER,
                    "Transferencia Recibida Demo");
        }
        if (roll < 94) {
            return new Row(date, 2_000 + round(random.nextInt(28_000)), TransactionType.INTEREST,
                    "Rendimientos Cuenta Demo");
        }
        return debit(date, balance, 1_000 + random.nextInt(8_000), TransactionType.FINANCIAL_TRANSACTION_TAX,
                "Impuesto Movimientos Demo");
    }

    /** A debit when the balance allows it, otherwise the same amount coming in so the balance never goes negative. */
    private Row debit(LocalDate date, long balance, int amount, TransactionType type, String description) {
        long value = round(amount);
        if (balance - value < 0) {
            return new Row(date, value, TransactionType.THIRD_PARTY_TRANSFER, "Transferencia Recibida Demo");
        }
        return new Row(date, -value, type, description);
    }

    private void seedRejections() {
        Instant now = clock.get();
        rejected.add(new DocumentRejection(
                sha256("demo-" + (++documentCounter)), DocumentStatus.FAILED, "import.notReconciled",
                Map.of("check", "RUNNING_BALANCE"), now));
        rejected.add(new DocumentRejection(
                sha256("demo-" + (++documentCounter)), DocumentStatus.UNSUPPORTED, "statement.unsupported",
                Map.of(), now));
    }

    private Plan plan(Account account, String from, String to, boolean withBalances,
            ReconciliationStatus reconciliation, long openingShift) {
        String parser = account.institution().equals(NU) ? NU_PARSER_ID : BANCOLOMBIA_SAVINGS_PARSER_ID;
        return new Plan(account, parser, LocalDate.parse(from), LocalDate.parse(to), withBalances, reconciliation,
                openingShift);
    }

    private String pick(String... options) {
        return options[random.nextInt(options.length)];
    }

    private static long round(long amount) {
        return amount / 100 * 100;
    }

    private static Money money(long pesos) {
        return new Money(BigDecimal.valueOf(pesos), COP);
    }

    private static SourcedMoney figure(String sha, long pesos, int line) {
        return new SourcedMoney(money(pesos), new SourceRef(sha, 1, line));
    }

    private static String sha256(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }
}
