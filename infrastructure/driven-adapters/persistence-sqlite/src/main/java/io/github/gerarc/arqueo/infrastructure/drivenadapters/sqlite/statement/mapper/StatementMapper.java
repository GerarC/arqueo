package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.importing.model.DocumentImport;
import io.github.gerarc.arqueo.domain.importing.model.ImportedStatement;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.FactIds;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.AccountRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.FigureRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.KeyRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.MovementSourceRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.PositionRow;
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
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Maps statements between the domain and the statement tables. Account, card, fund and portfolio statements. */
public final class StatementMapper {

    /** ISO 4217 code for "no currency", the currency column of figures that are numbers and not money. */
    private static final String NO_CURRENCY = "XXX";

    /** The fund figures that are numbers, not money. */
    private static final Set<String> FUND_DECIMALS = Set.of(FigureNames.FUND_UNIT_VALUE,
            FigureNames.FUND_OPENING_UNITS, FigureNames.FUND_CLOSING_UNITS, FigureNames.FUND_NET_RETURN_PERCENT,
            FigureNames.FUND_ANNUAL_FEE_PERCENT);

    /** Builds the rows to write for an imported document, one set per statement, in ordinal order. */
    public List<StatementRows> toRows(DocumentImport imported) {
        return imported.statements().stream()
                .sorted(java.util.Comparator.comparingInt(ImportedStatement::ordinal))
                .map(entry -> toRows(imported, entry))
                .toList();
    }

    /** Fails to compile when a new statement kind appears. */
    private StatementRows toRows(DocumentImport imported, ImportedStatement entry) {
        return switch (entry.statement()) {
            case AccountStatement statement -> accountStatementRows(imported, entry, statement);
            case CardStatement statement -> cardStatementRows(imported, entry, statement);
            case FundStatement statement -> fundStatementRows(imported, entry, statement);
            case PortfolioSnapshot statement -> portfolioRows(imported, entry, statement);
        };
    }

    private StatementRows accountStatementRows(
            DocumentImport imported, ImportedStatement entry, AccountStatement statement) {
        List<FigureRow> figures = new ArrayList<>();
        UUID statementId = statementId(imported, entry);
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
        return rows(imported, entry, StatementKinds.ACCOUNT_STATEMENT, figures);
    }

    /** The opening balance is stored as a recomputed figure; the printed figures go under {@code CARD_<FIGURE>}. */
    private StatementRows cardStatementRows(
            DocumentImport imported, ImportedStatement entry, CardStatement statement) {
        List<FigureRow> figures = new ArrayList<>();
        UUID statementId = statementId(imported, entry);
        figures.add(figure(statementId, FigureNames.OPENING_BALANCE, statement.openingBalance()));
        figures.add(figure(statementId, FigureNames.CLOSING_BALANCE, statement.closingBalance()));
        statement.figures().forEach((name, value) ->
                figures.add(figure(statementId, FigureNames.CARD_PREFIX + name.name(), value)));
        return rows(imported, entry, StatementKinds.CARD_STATEMENT, figures);
    }

    /**
     * The fund figures go under {@code FUND_<NAME>}. Units and percentages are not money: they are stored with the ISO
     * "no currency" code, which is used only here, and keep every decimal.
     */
    private StatementRows fundStatementRows(
            DocumentImport imported, ImportedStatement entry, FundStatement statement) {
        List<FigureRow> figures = new ArrayList<>();
        UUID statementId = statementId(imported, entry);
        figures.add(figure(statementId, FigureNames.OPENING_BALANCE, statement.openingBalance()));
        figures.add(figure(statementId, FigureNames.CLOSING_BALANCE, statement.closingBalance()));
        statement.figures().forEach((name, value) ->
                figures.add(figure(statementId, FigureNames.FUND_PREFIX + name.name(), value)));
        figures.add(decimal(statementId, FigureNames.FUND_UNIT_VALUE, statement.unitValue()));
        figures.add(decimal(statementId, FigureNames.FUND_OPENING_UNITS, statement.openingUnits()));
        figures.add(decimal(statementId, FigureNames.FUND_CLOSING_UNITS, statement.closingUnits()));
        figures.add(decimal(statementId, FigureNames.FUND_NET_RETURN_PERCENT, statement.netReturnPercent()));
        figures.add(decimal(statementId, FigureNames.FUND_ANNUAL_FEE_PERCENT, statement.annualFeePercent()));
        return rows(imported, entry, StatementKinds.FUND_STATEMENT, figures);
    }

    /**
     * A snapshot has no opening balance and no movements. The total portfolio is stored twice: as the closing
     * balance and under its {@code PORTFOLIO_} name. The positions go to their own table, in order.
     */
    private StatementRows portfolioRows(
            DocumentImport imported, ImportedStatement entry, PortfolioSnapshot statement) {
        List<FigureRow> figures = new ArrayList<>();
        UUID statementId = statementId(imported, entry);
        figures.add(figure(statementId, FigureNames.CLOSING_BALANCE, statement.closingBalance()));
        statement.figures().forEach((name, value) ->
                figures.add(figure(statementId, FigureNames.PORTFOLIO_PREFIX + name.name(), value)));
        List<PositionRow> positions = new ArrayList<>();
        List<PortfolioPosition> held = statement.positions();
        for (int index = 0; index < held.size(); index++) {
            positions.add(position(statementId, index, held.get(index)));
        }
        StatementRows base = rows(imported, entry, StatementKinds.PORTFOLIO_SNAPSHOT, figures);
        return new StatementRows(base.account(), base.statement(), base.figures(), base.movements(),
                base.sources(), positions);
    }

    private PositionRow position(UUID statementId, int ordinal, PortfolioPosition position) {
        return new PositionRow(
                FactIds.figure(statementId, "POSITION_" + ordinal).toString(),
                statementId.toString(),
                ordinal,
                position.kind().name(),
                position.label(),
                position.quantity().map(BigDecimal::toPlainString).orElse(null),
                position.unitPrice().map(price -> price.amount().toPlainString()).orElse(null),
                position.acquiredOn().map(LocalDate::toString).orElse(null),
                position.value().amount().toPlainString(),
                position.value().currency().getCurrencyCode(),
                position.source().page(),
                position.source().line());
    }

    private static UUID statementId(DocumentImport imported, ImportedStatement entry) {
        return FactIds.statement(imported.documentId(), entry.ordinal());
    }

    private StatementRows rows(
            DocumentImport imported, ImportedStatement entry, String kind, List<FigureRow> figures) {
        Statement statement = entry.statement();
        UUID accountId = FactIds.account(statement.account());
        UUID statementId = statementId(imported, entry);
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
                entry.ordinal(),
                accountId.toString(),
                kind,
                imported.parserId(),
                statement.period().from().toString(),
                statement.period().to().toString(),
                statement.reconciliation().name());

        List<MovementRow> movements = new ArrayList<>();
        List<MovementSourceRow> sources = new ArrayList<>();
        List<Transaction> transactions = statement.transactions();
        for (int index = 0; index < transactions.size(); index++) {
            Transaction transaction = transactions.get(index);
            MovementKey key = entry.keys().get(index);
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

    private FigureRow decimal(UUID statementId, String name, SourcedDecimal value) {
        return new FigureRow(
                FactIds.figure(statementId, name).toString(),
                statementId.toString(),
                name,
                value.value().toPlainString(),
                NO_CURRENCY,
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
                optional(head.sha256(), byName, FigureNames.OPENING_BALANCE),
                sourced(head.sha256(), required(byName, FigureNames.CLOSING_BALANCE)),
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    /** Rebuilds the stored document; an unknown kind fails with a clear exception. */
    public Statement toDocument(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> transactions) {
        return toDocument(head, figures, transactions, List.of());
    }

    /** Rebuilds the stored document, including the positions of a portfolio snapshot. */
    public Statement toDocument(StatementHeadRow head, List<FigureRow> figures,
            List<TransactionRow> transactions, List<PositionRow> positions) {
        return switch (head.kind()) {
            case StatementKinds.ACCOUNT_STATEMENT -> toAccountStatement(head, figures, transactions);
            case StatementKinds.CARD_STATEMENT -> toCardStatement(head, figures, transactions);
            case StatementKinds.FUND_STATEMENT -> toFundStatement(head, figures, transactions);
            case StatementKinds.PORTFOLIO_SNAPSHOT -> toPortfolioSnapshot(head, figures, positions);
            default -> throw new IllegalStateException("Unknown statement kind in the database: " + head.kind());
        };
    }

    private CardStatement toCardStatement(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> rows) {
        String sha = head.sha256();
        Map<CardFigure, SourcedMoney> printed = new EnumMap<>(CardFigure.class);
        for (FigureRow row : figures) {
            String name = row.name();
            if (name.equals(FigureNames.OPENING_BALANCE) || name.equals(FigureNames.CLOSING_BALANCE)) {
                continue; // the opening balance is recomputed from the closing balance and the movements
            }
            if (!name.startsWith(FigureNames.CARD_PREFIX)) {
                throw new IllegalStateException("Unknown card statement figure in the database: " + name);
            }
            try {
                printed.put(CardFigure.valueOf(name.substring(FigureNames.CARD_PREFIX.length())), sourced(sha, row));
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Unknown card statement figure in the database: " + name, e);
            }
        }
        return new CardStatement(
                sha,
                toAccount(head.account()),
                toPeriod(head),
                sourced(sha, required(byName(figures), FigureNames.CLOSING_BALANCE)),
                toTransactions(sha, rows),
                printed,
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    private PortfolioSnapshot toPortfolioSnapshot(
            StatementHeadRow head, List<FigureRow> figures, List<PositionRow> rows) {
        String sha = head.sha256();
        Map<PortfolioFigure, SourcedMoney> printed = new EnumMap<>(PortfolioFigure.class);
        for (FigureRow row : figures) {
            String name = row.name();
            if (name.equals(FigureNames.CLOSING_BALANCE)) {
                continue; // the total portfolio, stored again under its own name
            }
            if (!name.startsWith(FigureNames.PORTFOLIO_PREFIX)) {
                throw new IllegalStateException("Unknown portfolio statement figure in the database: " + name);
            }
            try {
                printed.put(PortfolioFigure.valueOf(name.substring(FigureNames.PORTFOLIO_PREFIX.length())),
                        sourced(sha, row));
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Unknown portfolio statement figure in the database: " + name, e);
            }
        }
        List<PortfolioPosition> positions = new ArrayList<>();
        for (PositionRow row : rows) {
            Money value = money(row.amount(), row.currency());
            positions.add(new PortfolioPosition(
                    PositionKind.valueOf(row.kind()),
                    row.label(),
                    Optional.ofNullable(row.quantity()).map(BigDecimal::new),
                    Optional.ofNullable(row.unitPrice()).map(price -> money(price, row.currency())),
                    Optional.ofNullable(row.acquiredOn()).map(LocalDate::parse),
                    value,
                    new SourceRef(sha, row.page(), row.line())));
        }
        StatementPeriod period = toPeriod(head);
        return new PortfolioSnapshot(
                sha,
                toAccount(head.account()),
                period,
                period.to(),
                printed,
                positions,
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    private FundStatement toFundStatement(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> rows) {
        String sha = head.sha256();
        Map<String, FigureRow> byName = byName(figures);
        Map<FundFigure, SourcedMoney> printed = new EnumMap<>(FundFigure.class);
        for (FigureRow row : figures) {
            String name = row.name();
            if (name.equals(FigureNames.OPENING_BALANCE) || name.equals(FigureNames.CLOSING_BALANCE)
                    || FUND_DECIMALS.contains(name)) {
                continue;
            }
            if (!name.startsWith(FigureNames.FUND_PREFIX)) {
                throw new IllegalStateException("Unknown fund statement figure in the database: " + name);
            }
            try {
                printed.put(FundFigure.valueOf(name.substring(FigureNames.FUND_PREFIX.length())), sourced(sha, row));
            } catch (IllegalArgumentException e) {
                throw new IllegalStateException("Unknown fund statement figure in the database: " + name, e);
            }
        }
        return new FundStatement(
                sha,
                toAccount(head.account()),
                toPeriod(head),
                sourced(sha, required(byName, FigureNames.OPENING_BALANCE)),
                sourced(sha, required(byName, FigureNames.CLOSING_BALANCE)),
                sourcedDecimal(sha, required(byName, FigureNames.FUND_OPENING_UNITS)),
                sourcedDecimal(sha, required(byName, FigureNames.FUND_CLOSING_UNITS)),
                sourcedDecimal(sha, required(byName, FigureNames.FUND_UNIT_VALUE)),
                printed,
                sourcedDecimal(sha, required(byName, FigureNames.FUND_NET_RETURN_PERCENT)),
                sourcedDecimal(sha, required(byName, FigureNames.FUND_ANNUAL_FEE_PERCENT)),
                toTransactions(sha, rows),
                ReconciliationStatus.valueOf(head.reconciliation()));
    }

    private static SourcedDecimal sourcedDecimal(String sha, FigureRow row) {
        return new SourcedDecimal(new BigDecimal(row.amount()), new SourceRef(sha, row.page(), row.line()));
    }

    private static List<Transaction> toTransactions(String sha, List<TransactionRow> rows) {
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
        return transactions;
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
        List<Transaction> transactions = toTransactions(sha, rows);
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
