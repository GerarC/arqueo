package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.PARSER_ID;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.CardStatement;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardRowsRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardSectionsSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Layout;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Section;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardSections;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Strategy for the monthly statement of a Bancolombia credit card: Visa, Mastercard and American Express (ADR 0012,
 * ADR 0024, ADR 0025). The document has one section per currency (pesos, dollars), each a summary page followed by
 * movements pages, and yields one statement per section, in document order, even a section without movements.
 *
 * <p>The card is one account (one credit limit shared by the currencies) identified by the last four digits of the
 * page header; each currency is a ledger of it. Statements are seen from the user's side: the transaction amount is
 * minus the printed value and the closing balance is minus the exact debt (or the credit balance, when the card is
 * in credit). The opening balance is the printed previous balance (stored as {@link CardFigure#PREVIOUS_BALANCE}).
 *
 * <p>Reconciliation is exact. The debt is derived from the printed components, never taken from the debt line, which
 * the bank rounds up to the whole currency unit; that rounding is itself checked. All sections must reconcile or the
 * whole document fails (ADR 0025).
 */
public final class BancolombiaCardParser implements StatementParser {

    private final System.Logger log = System.getLogger(BancolombiaCardParser.class.getName());

    @Override
    public String id() {
        return PARSER_ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean summary = false;
        boolean details = false;
        boolean currency = false;
        boolean card = false;
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            summary |= BancolombiaCardSections.isSummaryTitle(key);
            details |= BancolombiaCardSections.isDetailsTitle(key);
            currency |= BancolombiaCardSections.hasCurrencyLabel(key);
            card |= BancolombiaCardSections.cardDigits(line).isPresent();
        }
        return summary && details && currency && card;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "BancolombiaCardParser", document.pages().size());
        List<Statement> result = parseDocument(document);
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "BancolombiaCardParser", result.size());
        return result;
    }

    private List<Statement> parseDocument(ExtractedDocument document) {
        String sha = document.sha256();
        Layout layout = BancolombiaCardSections.split(DocumentLines.of(document));
        Account account = Account.identifyByLast4(INSTITUTION, AccountKind.CREDIT_CARD, layout.last4());

        List<Parsed> parsed = new ArrayList<>();
        for (Section section : layout.sections()) {
            parsed.add(parseSection(section, sha));
        }

        // The credit line is shared by every ledger of the card and printed in pesos, so it only tells the pesos debt
        // when no other ledger owes anything and no credit balance moved between ledgers (those rows break it).
        boolean creditBalanceMoved = parsed.stream().anyMatch(p -> p.rows().stream().anyMatch(BancolombiaCardRowsRow::movesCreditBalance));
        List<Statement> statements = new ArrayList<>();
        for (Parsed section : parsed) {
            boolean othersClear = parsed.stream().filter(other -> other != section)
                    .allMatch(other -> other.exactDebt().signum() <= 0);
            reconcile(section, !creditBalanceMoved && othersClear);
            statements.add(statement(section, account, sha));
        }
        return List.copyOf(statements);
    }

    private static Parsed parseSection(Section section, String sha) {
        BancolombiaCardSectionsSummary summary = BancolombiaCardSections.readSummary(section.summary(), section.currency(), sha);
        rejectUnsupported(summary.figures());
        List<BancolombiaCardRowsRow> rows = BancolombiaCardRows.read(section.details(), summary.period(), section.currency(), sha);
        return new Parsed(section.currency(), summary, rows, exactDebt(summary.figures(), section.currency()));
    }

    /**
     * Late interest and advances never seen in a real statement fail loudly until a sample shows how they look. Current
     * interest has been seen: it is part of the exact debt, so the reconciliation checks it.
     */
    private static void rejectUnsupported(Map<CardFigure, SourcedMoney> figures) {
        for (CardFigure figure : List.of(CardFigure.LATE_INTEREST, CardFigure.ADVANCES)) {
            SourcedMoney value = figures.get(figure);
            if (value.money().signum() != 0) {
                throw new StatementParseException("unsupportedCharge", value.source().page(), value.source().line());
            }
        }
    }

    /**
     * Previous balance plus the month's charges minus the payments: positive is a debt, negative a credit balance.
     * The printed credit balance is a result of this sum, not another term of it.
     */
    private static Money exactDebt(Map<CardFigure, SourcedMoney> figures, Currency currency) {
        Money exact = Money.zero(currency);
        for (CardFigure figure : List.of(CardFigure.PREVIOUS_BALANCE, CardFigure.NEW_CHARGES, CardFigure.LATE_INTEREST,
                CardFigure.CURRENT_INTEREST, CardFigure.ADVANCES, CardFigure.OTHER_CHARGES)) {
            exact = exact.plus(figures.get(figure).money());
        }
        return exact.minus(paymentsMagnitude(figures));
    }

    /** "Pagos / abonos" as a positive amount, whatever sign the document prints it with. */
    private static Money paymentsMagnitude(Map<CardFigure, SourcedMoney> figures) {
        Money payments = figures.get(CardFigure.PAYMENTS).money();
        return payments.signum() < 0 ? payments.negate() : payments;
    }

    // ---------------------------------------------------------------- statement

    private static Statement statement(Parsed section, Account account, String sha) {
        Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
        figures.putAll(section.summary().figures());
        if (!section.currency().equals(BancolombiaCardSectionsConstants.COP)) {
            // Printed in pesos and shared by the card: not a figure of a dollars ledger (a statement has one currency).
            figures.remove(CardFigure.CREDIT_LIMIT);
            figures.remove(CardFigure.AVAILABLE_CREDIT);
        }
        SourceRef source = figures.get(CardFigure.PRINTED_DEBT).source();
        SourcedMoney closing = new SourcedMoney(section.exactDebt().negate(), source);

        List<Transaction> transactions = new ArrayList<>();
        for (BancolombiaCardRowsRow row : section.rows()) {
            transactions.add(new Transaction(row.date(), row.printed().negate(), row.description(), type(row),
                    Optional.empty(), Optional.empty(), row.source()));
        }
        return new CardStatement(sha, account, section.summary().period(), closing, transactions, figures,
                ReconciliationStatus.RECONCILED);
    }

    private static TransactionType type(BancolombiaCardRowsRow row) {
        return switch (row.kind()) {
            case PAYMENT -> TransactionType.CARD_PAYMENT;
            case FEE -> TransactionType.COMMISSION;
            case INTEREST -> TransactionType.CARD_INTEREST;
            case CREDIT_BALANCE_MOVED_OUT, CREDIT_BALANCE_MOVED_IN -> TransactionType.INTERNAL_TRANSFER;
            case PURCHASE -> row.printed().signum() < 0 ? TransactionType.CARD_REFUND : TransactionType.UNCLASSIFIED;
            case CREDIT_BALANCE_REFUND -> TransactionType.UNCLASSIFIED;
        };
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows or components imply; "actual" is what the document prints. */
    private static void reconcile(Parsed section, boolean creditLineComparable) {
        Map<CardFigure, SourcedMoney> figures = section.summary().figures();
        Currency currency = section.currency();
        Money zero = Money.zero(currency);
        Money exact = section.exactDebt();

        // Balance equation: a negative sum is a credit balance, a positive one is the debt (rounded up when printed).
        SourcedMoney creditBalance = figures.get(CardFigure.CREDIT_BALANCE);
        expect(Check.BALANCE_EQUATION, creditBalance.source(), exact.signum() < 0 ? exact.negate() : zero,
                creditBalance.money());
        Money roundedDebt = exact.signum() > 0
                ? new Money(exact.amount().setScale(0, RoundingMode.CEILING), currency) : zero;
        for (CardFigure printed : List.of(CardFigure.PRINTED_DEBT, CardFigure.TOTAL_PAYMENT)) {
            expect(Check.PRINTED_DEBT, figures.get(printed).source(), roundedDebt, figures.get(printed).money());
        }

        Money debits = zero;
        Money credits = zero;
        Money fees = zero;
        Money interest = zero;
        for (BancolombiaCardRowsRow row : section.rows()) {
            switch (row.kind()) {
                case FEE -> fees = fees.plus(row.printed());
                case INTEREST -> interest = interest.plus(row.printed());
                case PAYMENT, CREDIT_BALANCE_MOVED_IN -> credits = credits.plus(row.printed().negate());
                case CREDIT_BALANCE_MOVED_OUT -> debits = debits.plus(row.printed());
                case PURCHASE, CREDIT_BALANCE_REFUND -> {
                    if (row.printed().signum() < 0) {
                        credits = credits.plus(row.printed().negate());
                    } else {
                        debits = debits.plus(row.printed());
                    }
                }
            }
        }
        SourcedMoney charges = figures.get(CardFigure.NEW_CHARGES);
        expect(Check.TOTAL_DEBITS, charges.source(), debits, charges.money());
        SourcedMoney payments = figures.get(CardFigure.PAYMENTS);
        expect(Check.TOTAL_CREDITS, payments.source(), credits, paymentsMagnitude(figures));
        SourcedMoney otherCharges = figures.get(CardFigure.OTHER_CHARGES);
        expect(Check.FEES, otherCharges.source(), fees, otherCharges.money());
        SourcedMoney currentInterest = figures.get(CardFigure.CURRENT_INTEREST);
        expect(Check.FEES, currentInterest.source(), interest, currentInterest.money());

        SourcedMoney minimum = figures.get(CardFigure.MINIMUM_PAYMENT);
        SourcedMoney total = figures.get(CardFigure.TOTAL_PAYMENT);
        if (minimum.money().amount().compareTo(total.money().amount()) > 0) {
            throw new StatementReconciliationException(Check.MINIMUM_PAYMENT_LIMIT, minimum.source(), total.money(),
                    minimum.money());
        }

        // Limit minus available is the exact pesos debt only if the pesos ledger is the card's only debt and the card
        // is not in credit (it is then unknown whether the credit balance is added to the available credit).
        if (currency.equals(BancolombiaCardSectionsConstants.COP) && creditLineComparable && exact.signum() >= 0) {
            SourcedMoney limit = figures.get(CardFigure.CREDIT_LIMIT);
            Money used = limit.money().minus(figures.get(CardFigure.AVAILABLE_CREDIT).money());
            expect(Check.CREDIT_LINE, limit.source(), exact, used);
        }
    }

    private static void expect(Check check, SourceRef where, Money expected, Money actual) {
        if (expected.amount().compareTo(actual.amount()) != 0) {
            throw new StatementReconciliationException(check, where, expected, actual);
        }
    }
}
