package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardExtras;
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
import io.github.gerarc.arqueo.domain.statement.model.*;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.*;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardSections;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardStatements;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants;

import java.math.RoundingMode;
import java.util.*;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.PARSER_ID;

/**
 * Strategy for the monthly statement of a Bancolombia credit card: Visa, Mastercard and American Express. The
 * document has one section per currency (pesos, dollars), each a summary page followed by
 * movements pages, and yields one statement per section, in document order, even a section without movements.
 *
 * <p>The card is one account (one credit limit shared by the currencies) identified by the last four digits of the
 * page header; each currency is a ledger of it. Statements are seen from the user's side: the transaction amount is
 * minus the printed value and the closing balance is minus the exact debt (or the credit balance, when the card is
 * in credit). The opening balance is the printed previous balance (stored as {@link CardFigure#PREVIOUS_BALANCE}).
 *
 * <p>Reconciliation is exact. The debt is derived from the printed components, never taken from the debt line, which
 * the bank rounds up to the whole currency unit; that rounding is itself checked. All sections must reconcile or the
 * whole document fails.
 */
public final class BancolombiaCardParser implements StatementParser {

    private final System.Logger log = System.getLogger(BancolombiaCardParser.class.getName());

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

        return BancolombiaCardStatements.build(parsed, account, sha);
    }

    private static Parsed parseSection(Section section, String sha) {
        BancolombiaCardSectionsSummary summary = BancolombiaCardSections.readSummary(section.summary(), section.currency(), sha);
        BancolombiaCardStatements.rejectUnsupported(summary.figures(),
                List.of(CardFigure.LATE_INTEREST, CardFigure.ADVANCES));
        List<BancolombiaCardRowsRow> rows = BancolombiaCardRows.read(section.details(), summary.period(), section.currency(), sha);
        return new Parsed(section.currency(), summary, rows, BancolombiaCardStatements.exactDebt(summary.figures(), section.currency()),
                BancolombiaCardExtras.newerDueDate(section.summary().lines(), sha));
    }
}
