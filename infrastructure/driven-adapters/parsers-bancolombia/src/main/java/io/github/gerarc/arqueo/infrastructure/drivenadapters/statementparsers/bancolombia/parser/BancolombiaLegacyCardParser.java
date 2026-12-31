package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import java.util.Optional;
import io.github.gerarc.arqueo.domain.statement.model.ParserFormat;
import java.util.stream.Stream;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardExtras;
import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardRowsRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardSectionsSummary;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Layout;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Section;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaCardStatements;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaLegacyCardRows;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.BancolombiaLegacyCardSections;

import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaLegacyCardConstants.FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_DETAILS_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardSectionsConstants.KEY_SUMMARY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaLegacyCardConstants.KEY_PAYMENT_COUPON;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaLegacyCardConstants.PARSER_ID;

/**
 * Strategy for the older layout of the Bancolombia credit card statement (2024 and before): one page per currency
 * with a payment coupon, the summary boxes and the movements table together. It reads the figures and rows of that
 * layout and hands them to the same reconciliation as {@link BancolombiaCardParser} ({@link BancolombiaCardStatements}),
 * so the rules are identical and a statement that does not reconcile is never returned.
 */
public final class BancolombiaLegacyCardParser implements StatementParser {

    private final System.Logger log = System.getLogger(BancolombiaLegacyCardParser.class.getName());

    @Override
    public Optional<ParserFormat> format() {
        return Optional.of(FORMAT);
    }

    @Override
    public String id() {
        return PARSER_ID;
    }

    /** The coupon, the "ESTADO DE CUENTA EN" heading and the summary title, and none of the newer layout's titles. */
    /** 2: dates, rates and per-line details are kept. */
    @Override
    public int revision() {
        return 2;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean coupon = false;
        boolean statementIn = false;
        boolean summary = false;
        boolean newerDetails = false;
        boolean card = false;
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = DocumentLines.key(line.text());
            coupon |= key.contains(KEY_PAYMENT_COUPON);
            statementIn |= BancolombiaLegacyCardSections.sectionCurrency(line).isPresent();
            summary |= key.contains(KEY_SUMMARY_TITLE);
            newerDetails |= key.contains(KEY_DETAILS_TITLE);
            card |= BancolombiaLegacyCardSections.cardDigits(line).isPresent();
        }
        return coupon && statementIn && summary && card && !newerDetails;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "BancolombiaLegacyCardParser",
                document.pages().size());
        String sha = document.sha256();
        Layout layout = BancolombiaLegacyCardSections.split(DocumentLines.of(document));
        Account account = Account.identifyByLast4(INSTITUTION, AccountKind.CREDIT_CARD, layout.last4());
        List<Parsed> parsed = new ArrayList<>();
        for (Section section : layout.sections()) {
            parsed.add(parseSection(section, sha));
        }
        List<Statement> result = BancolombiaCardStatements.build(parsed, account, sha);
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "BancolombiaLegacyCardParser",
                result.size());
        return result;
    }

    private static Parsed parseSection(Section section, String sha) {
        BancolombiaCardSectionsSummary summary =
                BancolombiaLegacyCardSections.readSummary(section.summary(), section.currency(), sha);
        BancolombiaCardStatements.rejectUnsupported(summary.figures(), List.of(CardFigure.LATE_INTEREST));
        List<BancolombiaCardRowsRow> rows =
                BancolombiaLegacyCardRows.read(section.details(), summary.period(), section.currency(), sha);
        return new Parsed(section.currency(), summary, rows,
                BancolombiaCardStatements.exactDebt(summary.figures(), section.currency()),
                BancolombiaCardExtras.legacyDueDate(Stream.concat(Stream.of(section.summary()), section.details().stream())
                        .flatMap(page -> page.lines().stream()).toList(), sha));
    }
}
