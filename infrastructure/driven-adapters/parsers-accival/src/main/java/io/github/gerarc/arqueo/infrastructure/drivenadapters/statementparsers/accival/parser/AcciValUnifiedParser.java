package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.parser;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import java.util.LinkedHashMap;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.shared.utils.FactMapper;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedDecimal;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundFigure;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Concept;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Fund;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Kind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Row;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.AcciYValFundPage;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.AcciYValPortfolioPages;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValFundPageConstants;

import java.math.BigDecimal;
import java.util.*;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValUnifiedParserConstants.*;

/**
 * Strategy for the unified investment statement of Acciones y Valores (Trii platform). In this batch it reads only
 * the portfolio summary and detail pages into one portfolio snapshot (returned first) and the per-fund
 * extracts ("Extracto Fondos" pages) into one {@link FundStatement} per fund page, in page order, in pesos.
 *
 * <p>The investor block of each page (name, ID, address, advisor) is never read. The trust number printed under
 * "Encargo" identifies the account and is never kept. Movement amounts are unsigned: deposits
 * (CONSTITUCIO..., ADICION) are positive, withdrawals (CANCELACION) and the withholding (RTE/FTE, paid by
 * redeeming units) negative. The net yield is signed here (a loss is negative); when it is not zero one synthetic
 * INTEREST movement dated at the end of the period carries it, so the movements add up to the change of balance.
 *
 * <p>Reconciliation is mandatory and runs per fund page; one failure fails the whole document. GMF, paid yield and
 * reclassifications have no sample with a value: a non-zero one fails loudly instead of being ignored.
 */
public final class AcciValUnifiedParser implements StatementParser {

    private final System.Logger log = System.getLogger(AcciValUnifiedParser.class.getName());

    @Override
    public Optional<ParserFormat> format() {
        return Optional.of(FORMAT);
    }

    @Override
    public String id() {
        return PARSER_ID;
    }

    /** 2: dates, rates and per-line details are kept. */
    @Override
    public int revision() {
        return 2;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        List<String> missing = new ArrayList<>(DETECTION_KEYS);
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            missing.removeIf(key::contains);
        }
        return missing.isEmpty();
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "AcciValUnifiedParser", document.pages().size());
        List<Statement> result = parseDocument(document);
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "AcciValUnifiedParser", result.size());
        return result;
    }

    private List<Statement> parseDocument(ExtractedDocument document) {
        String sha = document.sha256();
        List<Statement> statements = new ArrayList<>();
        for (PageContent page : document.pages()) {
            List<NumberedLine> lines = DocumentLines.ofPage(page);
            if (isFundPage(lines)) {
                statements.add(statement(sha, AcciYValFundPage.read(lines, sha))
                        .withTerms(returns(lines, sha)));
            }
        }
        // A statement with no fund page (cash and shares only) is valid: the portfolio pages reconcile it alone.
        List<FundStatement> funds = statements.stream().map(FundStatement.class::cast).toList();
        List<Statement> result = new ArrayList<>();
        result.add(AcciYValPortfolioPages.read(document.pages(), sha, funds));
        result.addAll(statements);
        return List.copyOf(result);
    }

    /** A fund page prints both the "Extracto Fondos" title and the "Nuevo saldo" row. */
    private static boolean isFundPage(List<NumberedLine> lines) {
        boolean title = false;
        boolean balance = false;
        for (NumberedLine line : lines) {
            String key = DocumentLines.key(line.text());
            title |= key.contains(KEY_FUND_TITLE);
            balance |= key.contains(KEY_NEW_BALANCE);
        }
        return title && balance;
    }

    // ---------------------------------------------------------------- statement

    /** The historical returns table of a fund page: each window prints its percentage before a "%" sign. */
    private static List<Term> returns(List<NumberedLine> lines, String sha) {
        Map<String, Term> found = new LinkedHashMap<>();
        for (NumberedLine line : lines) {
            List<TextWord> words = line.text().words();
            for (int i = 0; i < words.size(); i++) {
                String window = RETURN_WINDOWS.get(words.get(i).text());
                if (window == null || words.get(i).x() < RETURNS_MIN_X) {
                    continue;
                }
                for (int j = i + 2; j < words.size(); j++) {
                    String value = words.get(j - 1).text();
                    if (words.get(j).text().equals("%") && RETURN_VALUE.matcher(value).matches()) {
                        found.putIfAbsent(window, new Term(TermKind.FUND_RETURN, window,
                                new BigDecimal(value.replace(',', '.')).stripTrailingZeros().toPlainString(),
                                new SourceRef(sha, line.page(), line.number())));
                        break;
                    }
                }
            }
        }
        return List.copyOf(found.values());
    }

    private static FundStatement statement(String sha, Fund fund) {
        Map<String, Concept> c = fund.concepts();
        rejectUnsupported(c);
        reconcile(fund);

        Map<FundFigure, SourcedMoney> figures = new EnumMap<>(FundFigure.class);
        figures.put(FundFigure.ADDITIONS, money(c.get(AcciValFundPageConstants.ADDITIONS)));
        figures.put(FundFigure.WITHDRAWALS, money(c.get(AcciValFundPageConstants.WITHDRAWALS)));
        figures.put(FundFigure.NET_YIELD, money(c.get(AcciValFundPageConstants.NET_YIELD)));
        figures.put(FundFigure.WITHHOLDING, money(c.get(AcciValFundPageConstants.WITHHOLDING)));

        List<Transaction> transactions = new ArrayList<>();
        for (Row row : fund.rows()) {
            Money amount = row.kind() == Kind.DEPOSIT ? row.pesos() : row.pesos().negate();
            TransactionType type = switch (row.kind()) {
                case DEPOSIT -> TransactionType.FUND_DEPOSIT;
                case WITHDRAWAL -> TransactionType.FUND_WITHDRAWAL;
                case WITHHOLDING -> TransactionType.WITHHOLDING_TAX;
            };
            transactions.add(new Transaction(row.date(), amount, row.description(), type, Optional.empty(),
                    Optional.of(row.balance()), row.source()));
        }
        Concept netYield = c.get(AcciValFundPageConstants.NET_YIELD);
        if (netYield.pesos().signum() != 0) {
            transactions.add(new Transaction(fund.period().to(), netYield.pesos(), NET_YIELD_DESCRIPTION,
                    TransactionType.INTEREST, Optional.empty(), Optional.empty(), netYield.source()));
        }
        Concept previous = c.get(AcciValFundPageConstants.PREVIOUS_BALANCE);
        Concept next = c.get(AcciValFundPageConstants.NEW_BALANCE);
        return new FundStatement(sha, fund.account(), fund.period(), money(previous), money(next),
                new SourcedDecimal(previous.units(), previous.source()),
                new SourcedDecimal(next.units(), next.source()), fund.unitValue(), FactMapper.untranslated(figures, AcciValFundPageConstants.FACTS), Optional.of(fund.netReturn()),
                Optional.of(fund.annualFee()), transactions, ReconciliationStatus.RECONCILED,
                FactMapper.map(figures, AcciValFundPageConstants.FACTS, AcciValFundPageConstants.WITHOUT_FACT));
    }

    private static SourcedMoney money(Concept concept) {
        return new SourcedMoney(concept.pesos(), concept.source());
    }

    /** No sample has a value in these rows, so a value is refused rather than guessed. */
    private static void rejectUnsupported(Map<String, Concept> concepts) {
        for (String name : List.of(AcciValFundPageConstants.GMF, AcciValFundPageConstants.PAID_YIELD,
                AcciValFundPageConstants.RECLASSIFICATION_IN, AcciValFundPageConstants.RECLASSIFICATION_OUT)) {
            Concept concept = concepts.get(name);
            if (concept.pesos().signum() != 0 || concept.units().signum() != 0) {
                throw new StatementParseException("unsupportedFigure", concept.source().page(),
                        concept.source().line(), Map.of("field", name));
            }
        }
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows or components imply; "actual" is what the document prints. */
    private static void reconcile(Fund fund) {
        Map<String, Concept> c = fund.concepts();
        Concept previous = c.get(AcciValFundPageConstants.PREVIOUS_BALANCE);
        Concept additions = c.get(AcciValFundPageConstants.ADDITIONS);
        Concept withdrawals = c.get(AcciValFundPageConstants.WITHDRAWALS);
        Concept netYield = c.get(AcciValFundPageConstants.NET_YIELD);
        Concept withholding = c.get(AcciValFundPageConstants.WITHHOLDING);
        Concept next = c.get(AcciValFundPageConstants.NEW_BALANCE);

        Money zero = Money.zero(AcciValFundPageConstants.COP);
        Money deposits = zero;
        Money redeemed = zero;
        Money withheld = zero;
        BigDecimal units = previous.units();
        for (Row row : fund.rows()) {
            switch (row.kind()) {
                case DEPOSIT -> {
                    deposits = deposits.plus(row.pesos());
                    units = units.add(row.units());
                }
                case WITHDRAWAL -> {
                    redeemed = redeemed.plus(row.pesos());
                    units = units.subtract(row.units());
                }
                case WITHHOLDING -> {
                    withheld = withheld.plus(row.pesos());
                    units = units.subtract(row.units());
                }
            }
        }

        Money equation = previous.pesos().plus(additions.pesos()).minus(withdrawals.pesos())
                .plus(netYield.pesos()).minus(withholding.pesos());
        expect(Check.BALANCE_EQUATION, next.source(), equation, next.pesos());
        expect(Check.TOTAL_CREDITS, additions.source(), deposits, additions.pesos());
        expect(Check.TOTAL_DEBITS, withdrawals.source(), redeemed, withdrawals.pesos());
        expect(Check.WITHHOLDING, withholding.source(), withheld, withholding.pesos());

        // Each row rounds its units to the sixth decimal, so the sum may be off by one unit of it per row.
        BigDecimal tolerance = UNIT_TOLERANCE.multiply(BigDecimal.valueOf(fund.rows().size()));
        if (units.subtract(next.units()).abs().compareTo(tolerance) > 0) {
            throw new StatementReconciliationException(Check.UNITS, next.source(), units, next.units());
        }

        BigDecimal value = next.units().multiply(fund.unitValue().value());
        BigDecimal allowed = next.pesos().amount().abs().multiply(VALUE_RELATIVE_TOLERANCE).max(VALUE_MIN_TOLERANCE);
        if (value.subtract(next.pesos().amount()).abs().compareTo(allowed) > 0) {
            throw new StatementReconciliationException(Check.UNIT_VALUE, next.source(), value,
                    next.pesos().amount());
        }
    }

    private static void expect(Check check, SourceRef where, Money expected, Money actual) {
        if (expected.amount().compareTo(actual.amount()) != 0) {
            throw new StatementReconciliationException(check, where, expected, actual);
        }
    }
}
