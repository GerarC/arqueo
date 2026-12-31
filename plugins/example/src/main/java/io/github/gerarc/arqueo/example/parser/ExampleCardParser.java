package io.github.gerarc.arqueo.example.parser;

import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.FigureKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.MovementKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.PageText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedFigure;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTerm;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserFormat;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.TermType;
import io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.CARD_HEADER;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.CARD_PARSER_ID;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.CURRENCY;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.INSTITUTION_CODE;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.INSTITUTION_NAME;

/**
 * Reads a made-up, one-page credit card statement (contract 4):
 *
 * <pre>
 * EXAMPLE BANK CARD STATEMENT
 * Card 0000000000001234
 * Period 2031-01-01 to 2031-01-31
 * Previous balance -100.00
 * Due date 2031-02-10
 * Minimum payment 10.00
 * 2031-01-05 Book shop -40.00
 * 2031-01-06 Payment 100.00
 * New balance -40.00
 * </pre>
 *
 * The balances are seen from the user's side, so a debt is negative. The due date and the minimum payment are what
 * make the card show up like any other in the card view.
 */
public final class ExampleCardParser implements StatementParser {

    @Override
    public String id() {
        return CARD_PARSER_ID;
    }

    @Override
    public Optional<ParserFormat> format() {
        return Optional.of(new ParserFormat(INSTITUTION_CODE, INSTITUTION_NAME, INSTITUTION_NAME,
                ProductKind.CREDIT_CARD));
    }

    @Override
    public boolean supports(DocumentText document) {
        return document.pages().stream().flatMap(page -> page.lines().stream())
                .anyMatch(line -> line.text().startsWith(CARD_HEADER));
    }

    @Override
    public List<ParsedStatement> parse(DocumentText document) {
        String card = null;
        LocalDate from = null;
        LocalDate to = null;
        BigDecimal opening = null;
        Position openingAt = null;
        BigDecimal closing = null;
        Position closingAt = null;
        List<ParsedFigure> figures = new ArrayList<>();
        List<ParsedTerm> terms = new ArrayList<>();
        List<ParsedTransaction> transactions = new ArrayList<>();
        for (PageText page : document.pages()) {
            for (LineText line : page.lines()) {
                String text = line.text();
                Position at = new Position(page.number(), line.number());
                String last = text.substring(text.lastIndexOf(' ') + 1);
                try {
                    if (text.startsWith("Card ")) {
                        card = last;
                    } else if (text.startsWith("Period ")) {
                        String[] parts = text.split(" ");
                        from = LocalDate.parse(parts[1]);
                        to = LocalDate.parse(last);
                    } else if (text.startsWith("Previous balance ")) {
                        opening = new BigDecimal(last);
                        openingAt = at;
                    } else if (text.startsWith("New balance ")) {
                        closing = new BigDecimal(last);
                        closingAt = at;
                    } else if (text.startsWith("Due date ")) {
                        terms.add(new ParsedTerm(TermType.DUE_DATE, "", LocalDate.parse(last).toString(), at));
                    } else if (text.startsWith("Minimum payment ")) {
                        figures.add(new ParsedFigure(FigureKind.MINIMUM_PAYMENT, "", new BigDecimal(last), at));
                    } else if (text.length() > 10 && text.charAt(4) == '-' && text.charAt(7) == '-') {
                        BigDecimal amount = new BigDecimal(last);
                        String description = text.substring(11, text.lastIndexOf(' '));
                        transactions.add(new ParsedTransaction(LocalDate.parse(text.substring(0, 10)), amount,
                                description, amount.signum() > 0 ? MovementKind.INTERNAL_TRANSFER
                                        : MovementKind.EXPENSE, at));
                    }
                } catch (DateTimeParseException | NumberFormatException | IndexOutOfBoundsException e) {
                    throw new StatementFormatException("invalidRow", at.page(), at.line());
                }
            }
        }
        if (card == null || from == null || opening == null || closing == null) {
            throw new StatementFormatException("missingHeader", 0, 0);
        }
        return List.of(new ParsedStatement(INSTITUTION_CODE, card, from, to, CURRENCY, opening, openingAt, closing,
                closingAt, transactions, ProductKind.CREDIT_CARD, figures, terms, Optional.empty()));
    }
}
