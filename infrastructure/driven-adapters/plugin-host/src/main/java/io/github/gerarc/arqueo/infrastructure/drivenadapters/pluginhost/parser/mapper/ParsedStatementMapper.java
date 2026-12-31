package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.parser.mapper;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.shared.model.Fact;
import io.github.gerarc.arqueo.domain.shared.model.FactKind;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.FigureKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedFigure;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTerm;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedUnits;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.TermType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.CHARGES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.FIGURES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.MAGNITUDES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.PARSE_INVALID_STATEMENT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.plugin.utils.constants.PluginHostConstants.TERMS;

/**
 * Turns what a plugin parser read into a statement of the domain. The application, not the plugin, decides whether the
 * statement reconciles: the opening balance plus the movements (and, on a fund, the investment return) must equal the
 * closing balance, or nothing is kept. Figures, dates, rates and line details are accepted only where the product has
 * them, so every institution fills the same model (ADR 0036).
 */
public final class ParsedStatementMapper {

    private ParsedStatementMapper() {
    }

    public static ParserFormat toDomain(io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserFormat format) {
        return new ParserFormat(new Institution(format.institution()), format.institutionName(),
                format.institutionShortName(), kind(format.kind()));
    }

    /**
     * @throws StatementReconciliationException when the balances do not add up
     * @throws StatementParseException          when the statement cannot be represented (bad currency, period, a
     *                                          figure its product does not have...)
     */
    public static Statement toDomain(ParsedStatement parsed, String fileSha256) {
        Currency currency = currency(parsed);
        StatementPeriod period = period(parsed);
        Account account = account(parsed);
        SourcedMoney opening = sourced(parsed.openingBalance(), currency, fileSha256, parsed.openingAt());
        SourcedMoney closing = sourced(parsed.closingBalance(), currency, fileSha256, parsed.closingAt());
        requireAllowed(parsed);
        List<Fact> facts = facts(parsed, currency, fileSha256);
        List<Term> terms = terms(parsed, fileSha256);

        List<Transaction> transactions = new ArrayList<>();
        Money credits = Money.zero(currency);
        Money debits = Money.zero(currency);
        for (ParsedTransaction row : parsed.transactions()) {
            Money amount = money(row.amount(), currency, row.at());
            transactions.add(new Transaction(row.date(), amount, row.description(), typeOf(parsed.kind(), row),
                    Optional.empty(), Optional.empty(), source(fileSha256, row.at()), detail(row, currency)));
            if (amount.amount().signum() > 0) {
                credits = credits.plus(amount);
            } else {
                debits = debits.plus(amount);
            }
        }
        Money computed = facts.stream().filter(fact -> fact.kind() == FactKind.INVESTMENT_RETURN)
                .map(fact -> fact.value().money())
                .reduce(opening.money().plus(credits).plus(debits), Money::plus);
        if (computed.amount().compareTo(closing.money().amount()) != 0) {
            throw new StatementReconciliationException(Check.CLOSING_BALANCE, closing.source(), closing.money(),
                    computed);
        }

        SourcedMoney in = new SourcedMoney(credits, closing.source());
        SourcedMoney out = new SourcedMoney(debits.negate(), closing.source());
        return switch (parsed.kind()) {
            case SAVINGS -> new AccountStatement(fileSha256, account, period, opening, closing, transactions,
                    new AccountStatementSummary(in, out), ReconciliationStatus.RECONCILED, facts, terms);
            // A card prints what it owed as a positive figure.
            case CREDIT_CARD -> new CardStatement(fileSha256, account, period, closing, transactions,
                    Map.of(CardFigure.PREVIOUS_BALANCE,
                            new SourcedMoney(opening.money().negate(), opening.source())),
                    ReconciliationStatus.RECONCILED, facts, terms);
            case INVESTMENT_FUND -> fund(parsed, fileSha256, account, period, opening, closing, transactions, in, out,
                    facts, terms);
        };
    }

    private static FundStatement fund(ParsedStatement parsed, String sha, Account account, StatementPeriod period,
            SourcedMoney opening, SourcedMoney closing, List<Transaction> transactions, SourcedMoney in,
            SourcedMoney out, List<Fact> facts, List<Term> terms) {
        ParsedUnits units = parsed.units().orElseThrow(() -> invalid(parsed.openingAt()));
        try {
            return new FundStatement(sha, account, period, opening, closing,
                    decimal(units.openingUnits(), sha, units.openingAt()),
                    decimal(units.closingUnits(), sha, units.closingAt()),
                    decimal(units.unitValue(), sha, units.unitValueAt()),
                    Map.of(FundFigure.ADDITIONS, in, FundFigure.WITHDRAWALS, out),
                    units.netReturnPercent().map(percent -> decimal(percent.value(), sha, percent.at())),
                    units.annualFeePercent().map(percent -> decimal(percent.value(), sha, percent.at())),
                    transactions, ReconciliationStatus.RECONCILED, facts, terms);
        } catch (IllegalArgumentException _) {
            throw invalid(units.openingAt());
        }
    }

    /** Units only on a fund, line details only on a card; each figure and date only where the product has it. */
    private static void requireAllowed(ParsedStatement parsed) {
        ProductKind kind = parsed.kind();
        if (kind != ProductKind.INVESTMENT_FUND && parsed.units().isPresent()) {
            throw invalid(parsed.openingAt());
        }
        for (ParsedTransaction row : parsed.transactions()) {
            if (kind != ProductKind.CREDIT_CARD && row.detail().isPresent()) {
                throw invalid(row.at());
            }
        }
        for (ParsedFigure figure : parsed.figures()) {
            if (!FIGURES.get(kind).contains(figure.kind()) || wrongSign(figure)) {
                throw invalid(figure.at());
            }
        }
        for (ParsedTerm term : parsed.terms()) {
            if (TERMS.get(kind) != term.type()) {
                throw invalid(term.at());
            }
        }
    }

    private static boolean wrongSign(ParsedFigure figure) {
        int sign = figure.amount().signum();
        return CHARGES.contains(figure.kind()) && sign > 0 || MAGNITUDES.contains(figure.kind()) && sign < 0;
    }

    private static List<Fact> facts(ParsedStatement parsed, Currency currency, String sha) {
        Set<String> seen = new HashSet<>();
        return parsed.figures().stream().map(figure -> {
            if (!seen.add(figure.kind() + " " + figure.detail())) {
                throw invalid(figure.at());
            }
            return new Fact(factKind(figure.kind()), figure.detail(),
                    sourced(figure.amount(), currency, sha, figure.at()));
        }).toList();
    }

    private static List<Term> terms(ParsedStatement parsed, String sha) {
        Set<String> seen = new HashSet<>();
        return parsed.terms().stream().map(term -> {
            if (!seen.add(term.type() + " " + term.detail())) {
                throw invalid(term.at());
            }
            try {
                String value = term.type() == TermType.DUE_DATE ? LocalDate.parse(term.value()).toString()
                        : new BigDecimal(term.value()).toPlainString();
                return new Term(termKind(term.type()), term.detail(), value, source(sha, term.at()));
            } catch (DateTimeParseException | NumberFormatException _) {
                throw invalid(term.at());
            }
        }).toList();
    }

    private static Optional<LineDetail> detail(ParsedTransaction row, Currency currency) {
        return row.detail().map(found -> new LineDetail(found.installment(), found.installments(),
                found.pending().map(amount -> money(amount, currency, row.at())), found.monthlyRate(),
                found.annualRate()));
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

    /** A card is identified by its last four digits, like the bundled card parsers do; the rest by the full number. */
    private static Account account(ParsedStatement parsed) {
        try {
            Institution institution = new Institution(parsed.institution());
            if (parsed.kind() == ProductKind.CREDIT_CARD) {
                String digits = parsed.accountNumber().replaceAll("\\D", "");
                return Account.identifyByLast4(institution, AccountKind.CREDIT_CARD,
                        digits.substring(Math.max(0, digits.length() - 4)));
            }
            return Account.identify(institution, kind(parsed.kind()), parsed.accountNumber());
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

    private static SourcedMoney sourced(BigDecimal amount, Currency currency, String sha, Position at) {
        return new SourcedMoney(money(amount, currency, at), source(sha, at));
    }

    private static SourcedDecimal decimal(BigDecimal value, String sha, Position at) {
        return new SourcedDecimal(value, source(sha, at));
    }

    private static SourceRef source(String fileSha256, Position at) {
        return new SourceRef(fileSha256, at.page(), at.line());
    }

    private static StatementParseException invalid(Position at) {
        return new StatementParseException(PARSE_INVALID_STATEMENT, at.page(), at.line());
    }

    private static TransactionType typeOf(ProductKind product, ParsedTransaction row) {
        boolean in = row.amount().signum() > 0;
        MovementKind kind = row.kind();
        return switch (product) {
            case SAVINGS -> switch (kind) {
                case INCOME -> TransactionType.OTHER_INCOME;
                case EXPENSE -> TransactionType.PURCHASE;
                case INTERNAL_TRANSFER -> TransactionType.INTERNAL_TRANSFER;
                case FEE -> TransactionType.MANAGEMENT_FEE;
                case INTEREST -> TransactionType.INTEREST;
            };
            // Money moved into a card from the user's own accounts is its payment.
            case CREDIT_CARD -> switch (kind) {
                case INCOME -> TransactionType.CARD_REFUND;
                case EXPENSE -> TransactionType.PURCHASE;
                case INTERNAL_TRANSFER -> in ? TransactionType.CARD_PAYMENT : TransactionType.INTERNAL_TRANSFER;
                case FEE -> TransactionType.MANAGEMENT_FEE;
                case INTEREST -> TransactionType.CARD_INTEREST;
            };
            case INVESTMENT_FUND -> kind == MovementKind.FEE ? TransactionType.MANAGEMENT_FEE
                    : in ? TransactionType.FUND_DEPOSIT : TransactionType.FUND_WITHDRAWAL;
        };
    }

    private static AccountKind kind(ProductKind kind) {
        return switch (kind) {
            case SAVINGS -> AccountKind.SAVINGS;
            case CREDIT_CARD -> AccountKind.CREDIT_CARD;
            case INVESTMENT_FUND -> AccountKind.INVESTMENT_FUND;
        };
    }

    private static FactKind factKind(FigureKind kind) {
        return switch (kind) {
            case INTEREST_EARNED -> FactKind.INTEREST_EARNED;
            case AVERAGE_BALANCE -> FactKind.AVERAGE_BALANCE;
            case INVESTMENT_RETURN -> FactKind.INVESTMENT_RETURN;
            case INTEREST_CHARGED -> FactKind.INTEREST_CHARGED;
            case FEE_CHARGED -> FactKind.FEE_CHARGED;
            case TAX -> FactKind.TAX;
            case CREDIT_LIMIT -> FactKind.CREDIT_LIMIT;
            case CREDIT_AVAILABLE -> FactKind.CREDIT_AVAILABLE;
            case MINIMUM_PAYMENT -> FactKind.MINIMUM_PAYMENT;
            case TOTAL_PAYMENT -> FactKind.TOTAL_PAYMENT;
        };
    }

    private static TermKind termKind(TermType type) {
        return switch (type) {
            case DUE_DATE -> TermKind.DUE_DATE;
            case ACCOUNT_RATE -> TermKind.ACCOUNT_RATE;
            case FUND_RETURN -> TermKind.FUND_RETURN;
        };
    }
}
