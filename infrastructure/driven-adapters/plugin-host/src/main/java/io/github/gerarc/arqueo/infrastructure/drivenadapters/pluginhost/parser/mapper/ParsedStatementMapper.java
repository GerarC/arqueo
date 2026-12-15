package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_INVALID_STATEMENT;

/**
 * Turns what a plugin parser read into a statement of the domain. The application, not the plugin, decides whether the
 * statement reconciles: the opening balance plus the movements must equal the closing balance, or nothing is kept.
 */
public final class ParsedStatementMapper {

    private ParsedStatementMapper() {
    }

    /**
     * @throws StatementReconciliationException when the balances do not add up
     * @throws StatementParseException          when the statement cannot be represented (bad currency, period...)
     */
    public static AccountStatement toDomain(ParsedStatement parsed, String fileSha256) {
        Currency currency = currency(parsed);
        StatementPeriod period = period(parsed);
        Account account = account(parsed);
        SourcedMoney opening = new SourcedMoney(money(parsed.openingBalance(), currency, parsed.openingAt()),
                source(fileSha256, parsed.openingAt()));
        SourcedMoney closing = new SourcedMoney(money(parsed.closingBalance(), currency, parsed.closingAt()),
                source(fileSha256, parsed.closingAt()));
        List<Transaction> transactions = new ArrayList<>();
        Money credits = Money.zero(currency);
        Money debits = Money.zero(currency);
        Money computed = opening.money();
        for (ParsedTransaction row : parsed.transactions()) {
            Money amount = money(row.amount(), currency, row.at());
            transactions.add(new Transaction(row.date(), amount, row.description(), typeOf(row.kind()),
                    Optional.empty(), Optional.empty(), source(fileSha256, row.at())));
            computed = computed.plus(amount);
            if (amount.amount().signum() > 0) {
                credits = credits.plus(amount);
            } else {
                debits = debits.plus(amount);
            }
        }
        if (computed.amount().compareTo(closing.money().amount()) != 0) {
            throw new StatementReconciliationException(Check.CLOSING_BALANCE, closing.source(), closing.money(),
                    computed);
        }
        AccountStatementSummary summary = new AccountStatementSummary(new SourcedMoney(credits, closing.source()),
                new SourcedMoney(debits.negate(), closing.source()), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
        return new AccountStatement(fileSha256, account, period, opening, closing, transactions, summary,
                ReconciliationStatus.RECONCILED);
    }

    private static Currency currency(ParsedStatement parsed) {
        try {
            return Currency.getInstance(parsed.currency());
        } catch (IllegalArgumentException _) {
            throw invalid(parsed.openingAt());
        }
    }

    private static StatementPeriod period(ParsedStatement parsed) {
        try {
            return new StatementPeriod(parsed.from(), parsed.to());
        } catch (IllegalArgumentException _) {
            throw invalid(parsed.openingAt());
        }
    }

    private static Account account(ParsedStatement parsed) {
        try {
            return Account.identify(new Institution(parsed.institution()), AccountKind.SAVINGS,
                    parsed.accountNumber());
        } catch (IllegalArgumentException _) {
            throw invalid(parsed.openingAt());
        }
    }

    private static Money money(BigDecimal amount, Currency currency, Position at) {
        try {
            return new Money(amount, currency);
        } catch (IllegalArgumentException _) {
            throw invalid(at);
        }
    }

    private static SourceRef source(String fileSha256, Position at) {
        return new SourceRef(fileSha256, at.page(), at.line());
    }

    private static StatementParseException invalid(Position at) {
        return new StatementParseException(PARSE_INVALID_STATEMENT, at.page(), at.line());
    }

    private static TransactionType typeOf(MovementKind kind) {
        return switch (kind) {
            case INCOME -> TransactionType.OTHER_INCOME;
            case EXPENSE -> TransactionType.PURCHASE;
            case INTERNAL_TRANSFER -> TransactionType.INTERNAL_TRANSFER;
            case FEE -> TransactionType.MANAGEMENT_FEE;
            case INTEREST -> TransactionType.INTEREST;
        };
    }
}
