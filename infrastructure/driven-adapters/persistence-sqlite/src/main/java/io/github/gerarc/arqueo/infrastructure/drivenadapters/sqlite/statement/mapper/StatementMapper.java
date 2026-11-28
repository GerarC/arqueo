package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.FigureRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.KeyRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementSourceRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementHeadRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.StatementRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TransactionRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.FigureNames;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementKinds;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Maps statements between the domain and the statement tables. Only account statements exist so far. */
public final class StatementMapper {

    private static final int STATEMENT_ORDINAL = 0;

    /** Builds the rows to write for an imported document; fails to compile when a new document kind appears. */
    public StatementRows toRows(DocumentImport imported) {
        return switch (imported.document()) {
            case AccountStatement statement -> accountStatementRows(imported, statement);
        };
    }

    private StatementRows accountStatementRows(DocumentImport imported, AccountStatement statement) {
        UUID accountId = FactIds.account(statement.account());
        UUID statementId = FactIds.statement(imported.documentId(), STATEMENT_ORDINAL);
        Account account = statement.account();
        AccountRow accountRow = new AccountRow(
                accountId.toString(),
                account.institution().code(),
                account.kind().name(),
                account.last4(),
                account.numberHash());
        StatementRow statementRow = new StatementRow(
                statementId.toString(),
                imported.documentId().toString(),
                STATEMENT_ORDINAL,
                accountId.toString(),
                StatementKinds.ACCOUNT_STATEMENT,
                imported.parserId(),
                statement.period().from().toString(),
                statement.period().to().toString(),
                statement.reconciliation().name());

        List<FigureRow> figures = new ArrayList<>();
        figures.add(figure(statementId, FigureNames.OPENING_BALANCE, statement.openingBalance()));
        figures.add(figure(statementId, FigureNames.CLOSING_BALANCE, statement.closingBalance()));
        AccountStatementSummary summary = statement.summary();
        figures.add(figure(statementId, FigureNames.TOTAL_CREDITS, summary.totalCredits()));
        figures.add(figure(statementId, FigureNames.TOTAL_DEBITS, summary.totalDebits()));
        summary.interestPaid().ifPresent(value -> figures.add(figure(statementId, FigureNames.INTEREST_PAID, value)));
        summary.withholdingTax()
                .ifPresent(value -> figures.add(figure(statementId, FigureNames.WITHHOLDING_TAX, value)));
        summary.financialTransactionTax()
                .ifPresent(value -> figures.add(figure(statementId, FigureNames.FINANCIAL_TRANSACTION_TAX, value)));
        summary.withdrawalCosts()
                .ifPresent(value -> figures.add(figure(statementId, FigureNames.WITHDRAWAL_COSTS, value)));

        List<MovementRow> movements = new ArrayList<>();
        List<MovementSourceRow> sources = new ArrayList<>();
        List<Transaction> transactions = statement.transactions();
        for (int index = 0; index < transactions.size(); index++) {
            Transaction transaction = transactions.get(index);
            MovementKey key = imported.keys().get(index);
            UUID movementId = FactIds.movement(accountId, key.value());
            movements.add(new MovementRow(
                    movementId.toString(),
                    accountId.toString(),
                    key.date().toString(),
                    transaction.amount().amount().toPlainString(),
                    key.currency(),
                    key.descriptionKey(),
                    key.occurrence(),
                    key.value(),
                    transaction.type().name()));
            Optional<Money> balance = transaction.balanceAfter();
            sources.add(new MovementSourceRow(
                    FactIds.movementSource(statementId, index).toString(),
                    movementId.toString(),
                    statementId.toString(),
                    index,
                    transaction.source().page(),
                    transaction.source().line(),
                    transaction.description(),
                    balance.map(money -> money.amount().toPlainString()).orElse(null),
                    balance.map(money -> money.currency().getCurrencyCode()).orElse(null)));
        }
        return new StatementRows(accountRow, statementRow, figures, movements, sources);
    }

    private FigureRow figure(UUID statementId, String name, SourcedMoney value) {
        return new FigureRow(
                FactIds.figure(statementId, name).toString(),
                statementId.toString(),
                name,
                value.money().amount().toPlainString(),
                value.money().currency().getCurrencyCode(),
                value.source().page(),
                value.source().line());
    }

    public Account toAccount(AccountRow row) {
        return new Account(
                new Institution(row.institutionCode()), AccountKind.valueOf(row.kind()), row.last4(), row.numberHash());
    }

    public MovementKey toKey(KeyRow row) {
        return new MovementKey(
                LocalDate.parse(row.bookingDate()),
                new BigDecimal(row.amount()),
                row.currency(),
                row.descriptionKey(),
                row.occurrence());
    }

    public StatementPeriod toPeriod(StatementHeadRow head) {
        return new StatementPeriod(LocalDate.parse(head.periodFrom()), LocalDate.parse(head.periodTo()));
    }

    public OverlappingStatement toOverlapping(StatementHeadRow head, List<KeyRow> keys) {
        return new OverlappingStatement(
                UUID.fromString(head.statementId()),
                UUID.fromString(head.documentId()),
                toPeriod(head),
                keys.stream().map(this::toKey).toList());
    }

    public StatementOverview toOverview(StatementHeadRow head, List<FigureRow> figures) {
        Map<String, FigureRow> byName = byName(figures);
        return new StatementOverview(
                UUID.fromString(head.statementId()),
                UUID.fromString(head.documentId()),
                head.sha256(),
                head.parserId(),
                toAccount(head.account()),
                toPeriod(head),
                sourced(head.sha256(), required(byName, FigureNames.OPENING_BALANCE)),
                sourced(head.sha256(), required(byName, FigureNames.CLOSING_BALANCE)),
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    /** Rebuilds the stored document; an unknown kind fails with a clear exception. */
    public SourceDocument toDocument(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> transactions) {
        return switch (head.kind()) {
            case StatementKinds.ACCOUNT_STATEMENT -> toAccountStatement(head, figures, transactions);
            default -> throw new IllegalStateException("Unknown statement kind in the database: " + head.kind());
        };
    }

    private AccountStatement toAccountStatement(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> rows) {
        String sha = head.sha256();
        Map<String, FigureRow> byName = byName(figures);
        AccountStatementSummary summary = new AccountStatementSummary(
                sourced(sha, required(byName, FigureNames.TOTAL_CREDITS)),
                sourced(sha, required(byName, FigureNames.TOTAL_DEBITS)),
                optional(sha, byName, FigureNames.INTEREST_PAID),
                optional(sha, byName, FigureNames.WITHHOLDING_TAX),
                optional(sha, byName, FigureNames.FINANCIAL_TRANSACTION_TAX),
                optional(sha, byName, FigureNames.WITHDRAWAL_COSTS));
        List<Transaction> transactions = new ArrayList<>();
        for (TransactionRow row : rows) {
            Optional<Money> balance = row.balanceAfter() == null
                    ? Optional.empty()
                    : Optional.of(money(row.balanceAfter(), row.balanceCurrency()));
            transactions.add(new Transaction(
                    LocalDate.parse(row.bookingDate()),
                    money(row.amount(), row.currency()),
                    row.description(),
                    TransactionType.valueOf(row.type()),
                    Optional.empty(),
                    balance,
                    new SourceRef(sha, row.page(), row.line())));
        }
        return new AccountStatement(
                sha,
                toAccount(head.account()),
                toPeriod(head),
                sourced(sha, required(byName, FigureNames.OPENING_BALANCE)),
                sourced(sha, required(byName, FigureNames.CLOSING_BALANCE)),
                transactions,
                summary,
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    private static Map<String, FigureRow> byName(List<FigureRow> figures) {
        Map<String, FigureRow> byName = new LinkedHashMap<>();
        figures.forEach(figure -> byName.put(figure.name(), figure));
        return byName;
    }

    private static FigureRow required(Map<String, FigureRow> byName, String name) {
        FigureRow row = byName.get(name);
        if (row == null) {
            throw new IllegalStateException("Missing statement figure in the database: " + name);
        }
        return row;
    }

    private static Optional<SourcedMoney> optional(String sha, Map<String, FigureRow> byName, String name) {
        return Optional.ofNullable(byName.get(name)).map(row -> sourced(sha, row));
    }

    private static SourcedMoney sourced(String sha, FigureRow row) {
        return new SourcedMoney(money(row), new SourceRef(sha, row.page(), row.line()));
    }

    private static Money money(FigureRow row) {
        return money(row.amount(), row.currency());
    }

    private static Money money(String amount, String currency) {
        return new Money(new BigDecimal(amount), Currency.getInstance(currency));
    }
}
