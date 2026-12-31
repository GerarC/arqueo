package io.github.gerarc.arqueo.example.parser;

import java.util.Optional;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ProductKind;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParserFormat;
import io.github.gerarc.arqueo.pluginapi.domain.parser.exception.StatementFormatException;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.DocumentText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.LineText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.PageText;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedStatement;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.ParsedTransaction;
import io.github.gerarc.arqueo.pluginapi.domain.parser.model.Position;
import io.github.gerarc.arqueo.pluginapi.domain.parser.spi.StatementParser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.INSTITUTION_NAME;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.CURRENCY;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.HEADER;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.INSTITUTION_CODE;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.LABEL_ACCOUNT;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.LABEL_CLOSING;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.LABEL_OPENING;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.LABEL_PERIOD;
import static io.github.gerarc.arqueo.example.utils.constants.ExampleConstants.PARSER_ID;

/**
 * Reads a made-up, one-page savings statement:
 *
 * <pre>
 * EXAMPLE BANK DEMO STATEMENT
 * Account 0000123456
 * Period 2031-01-01 to 2031-01-31
 * Opening balance 1000.00
 * 2031-01-05 Coffee shop -3.50
 * 2031-01-20 Salary demo 500.00
 * Closing balance 1496.50
 * </pre>
 *
 * A parser only reports what it read, with the position of every figure. It does not decide whether the statement
 * reconciles: Arqueo checks that the opening balance plus the movements equals the closing balance and rejects the
 * statement when it does not.
 */
public final class ExampleStatementParser implements StatementParser {

    @Override
    public String id() {
        return PARSER_ID;
    }

    @Override
    public Optional<ParserFormat> format() {
        return Optional.of(new ParserFormat(INSTITUTION_CODE, INSTITUTION_NAME, INSTITUTION_NAME,
                ProductKind.SAVINGS));
    }

    @Override
    public boolean supports(DocumentText document) {
        return document.pages().stream().flatMap(page -> page.lines().stream())
                .anyMatch(line -> line.text().startsWith(HEADER));
    }

    @Override
    public List<ParsedStatement> parse(DocumentText document) {
        String number = null;
        LocalDate from = null;
        LocalDate to = null;
        BigDecimal opening = null;
        Position openingAt = null;
        BigDecimal closing = null;
        Position closingAt = null;
        List<ParsedTransaction> transactions = new ArrayList<>();
        for (PageText page : document.pages()) {
            for (LineText line : page.lines()) {
                String text = line.text();
                Position at = new Position(page.number(), line.number());
                if (text.startsWith(LABEL_ACCOUNT)) {
                    number = text.substring(LABEL_ACCOUNT.length()).strip();
                } else if (text.startsWith(LABEL_PERIOD)) {
                    String[] parts = text.substring(LABEL_PERIOD.length()).strip().split(" to ");
                    if (parts.length != 2) {
                        throw new StatementFormatException("invalidPeriod", at.page(), at.line());
                    }
                    from = date(parts[0], at);
                    to = date(parts[1], at);
                } else if (text.startsWith(LABEL_OPENING)) {
                    opening = amount(text.substring(LABEL_OPENING.length()), at);
                    openingAt = at;
                } else if (text.startsWith(LABEL_CLOSING)) {
                    closing = amount(text.substring(LABEL_CLOSING.length()), at);
                    closingAt = at;
                } else if (looksLikeRow(text)) {
                    transactions.add(row(text, at));
                }
            }
        }
        require(number, LABEL_ACCOUNT);
        require(from, LABEL_PERIOD);
        require(opening, LABEL_OPENING);
        require(closing, LABEL_CLOSING);
        return List.of(new ParsedStatement(INSTITUTION_CODE, number, from, to, CURRENCY, opening, openingAt, closing,
                closingAt, transactions));
    }

    private static boolean looksLikeRow(String text) {
        return text.length() > 10 && text.charAt(4) == '-' && text.charAt(7) == '-';
    }

    private static ParsedTransaction row(String text, Position at) {
        int firstSpace = text.indexOf(' ');
        int lastSpace = text.lastIndexOf(' ');
        if (lastSpace <= firstSpace) {
            throw new StatementFormatException("invalidRow", at.page(), at.line());
        }
        return new ParsedTransaction(date(text.substring(0, firstSpace), at), amount(text.substring(lastSpace + 1), at),
                text.substring(firstSpace + 1, lastSpace).strip(), at);
    }

    private static LocalDate date(String text, Position at) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException e) {
            throw new StatementFormatException("invalidDate", at.page(), at.line());
        }
    }

    private static BigDecimal amount(String text, Position at) {
        try {
            return new BigDecimal(text.strip());
        } catch (NumberFormatException e) {
            throw new StatementFormatException("invalidAmount", at.page(), at.line());
        }
    }

    private static void require(Object value, String label) {
        if (value == null) {
            throw new StatementFormatException("missing" + label.strip(), 0, 0);
        }
    }
}
