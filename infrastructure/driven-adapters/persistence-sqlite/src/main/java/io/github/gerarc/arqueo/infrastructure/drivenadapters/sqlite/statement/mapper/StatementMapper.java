package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.mapper;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.TermRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.DetailRow;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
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
import io.github.gerarc.arqueo.domain.statement.model.*;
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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.row.*;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.FigureNames;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementKinds;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementMapperConstants.FUND_DECIMALS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.statement.utils.constants.StatementMapperConstants.NO_CURRENCY;

/** Maps statements between the domain and the statement tables. Account, card, fund and portfolio statements. */
public final class StatementMapper {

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
        statement.netReturnPercent().ifPresent(value ->
                figures.add(decimal(statementId, FigureNames.FUND_NET_RETURN_PERCENT, value)));
        statement.annualFeePercent().ifPresent(value ->
                figures.add(decimal(statementId, FigureNames.FUND_ANNUAL_FEE_PERCENT, value)));
        return rows(imported, entry, StatementKinds.FUND_STATEMENT, figures);
    }

    /**
     * A snapshot has no opening balance and no movements. The closing balance is what the brokerage account
     * itself holds (the total without the funds, which are accounts of their own); the whole total is stored under
     * its {@code PORTFOLIO_} name. The positions go to their own table, in order.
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
                base.sources(), positions, List.of(), List.of());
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
                position.costPrice().map(price -> price.amount().toPlainString()).orElse(null),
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
        UUID accountId = statement.account().id();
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
        List<DetailRow> details = new ArrayList<>();
        for (int i = 0; i < statement.transactions().size(); i++) {
            String sourceId = FactIds.movementSource(statementId, i).toString();
            statement.transactions().get(i).detail().ifPresent(detail -> details.add(detailRow(sourceId, detail)));
        }
        List<TermRow> terms = statement.terms().stream().map(term -> new TermRow(statementId.toString(),
                term.kind().name(), term.detail(), term.value(), term.source().page(), term.source().line()))
                .toList();
        List<FigureRow> all = new ArrayList<>(figures);
        statement.facts().forEach(fact -> all.add(figure(statementId, FigureNames.of(fact), fact.value())));
        return new StatementRows(accountRow, statementRow, all, movements, sources, List.of(), details, terms);
    }

    private static DetailRow detailRow(String sourceId, LineDetail detail) {
        return new DetailRow(sourceId, detail.installment().orElse(null), detail.installments().orElse(null),
                detail.pending().map(money -> money.amount().toPlainString()).orElse(null),
                detail.pending().map(money -> money.currency().getCurrencyCode()).orElse(null),
                detail.monthlyRate().map(BigDecimal::toPlainString).orElse(null),
                detail.annualRate().map(BigDecimal::toPlainString).orElse(null));
    }

    private static LineDetail toDetail(DetailRow row) {
        return new LineDetail(Optional.ofNullable(row.installment()), Optional.ofNullable(row.installments()),
                Optional.ofNullable(row.pendingAmount()).map(amount -> money(amount, row.pendingCurrency())),
                Optional.ofNullable(row.monthlyRate()).map(BigDecimal::new),
                Optional.ofNullable(row.annualRate()).map(BigDecimal::new));
    }

    /** The dates and rates read back for a statement. */
    public List<Term> toTerms(String sha, List<TermRow> rows) {
        return rows.stream().map(row -> new Term(TermKind.valueOf(row.kind()), row.detail(), row.value(),
                new SourceRef(sha, row.page(), row.line()))).toList();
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
                ReconciliationStatus.valueOf(head.reconciliation()),
                head.readAgain());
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
            if (FigureNames.isFact(name)) {
                continue;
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
                ReconciliationStatus.valueOf(head.reconciliation()),
                toFacts(sha, figures));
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
                    Optional.ofNullable(row.costPrice()).map(price -> money(price, row.currency())),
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
                    || FUND_DECIMALS.contains(name) || FigureNames.isFact(name)) {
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
                Optional.ofNullable(byName.get(FigureNames.FUND_NET_RETURN_PERCENT)).map(row -> sourcedDecimal(sha, row)),
                Optional.ofNullable(byName.get(FigureNames.FUND_ANNUAL_FEE_PERCENT)).map(row -> sourcedDecimal(sha, row)),
                toTransactions(sha, rows),
                ReconciliationStatus.valueOf(head.reconciliation()),
                toFacts(sha, figures));
    }

    private static List<Fact> toFacts(String sha, List<FigureRow> figures) {
        return figures.stream().filter(row -> FigureNames.isFact(row.name()))
                .map(row -> FigureNames.toFact(row.name(), sourced(sha, row))).toList();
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
                    new SourceRef(sha, row.page(), row.line()),
                    Optional.ofNullable(row.detail()).map(StatementMapper::toDetail)));
        }
        return transactions;
    }

    private AccountStatement toAccountStatement(
            StatementHeadRow head, List<FigureRow> figures, List<TransactionRow> rows) {
        String sha = head.sha256();
        Map<String, FigureRow> byName = byName(figures);
        AccountStatementSummary summary = new AccountStatementSummary(
                sourced(sha, required(byName, FigureNames.TOTAL_CREDITS)),
                sourced(sha, required(byName, FigureNames.TOTAL_DEBITS)));
        List<Transaction> transactions = toTransactions(sha, rows);
        return new AccountStatement(
                sha,
                toAccount(head.account()),
                toPeriod(head),
                sourced(sha, required(byName, FigureNames.OPENING_BALANCE)),
                sourced(sha, required(byName, FigureNames.CLOSING_BALANCE)),
                transactions,
                summary,
                ReconciliationStatus.valueOf(head.reconciliation()),
                toFacts(sha, figures));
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
