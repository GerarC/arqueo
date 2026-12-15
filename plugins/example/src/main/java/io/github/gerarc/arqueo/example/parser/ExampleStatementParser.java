package io.github.gerarc.arqueo.example.parser;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.Statement;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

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
 * It follows the rules of every parser: it recognises the document by its content, attaches a source to every figure,
 * checks that opening balance plus movements equals the closing balance, and never returns a statement that does not
 * reconcile.
 */
public final class ExampleStatementParser implements StatementParser {

    private static final Currency MONEY_CURRENCY = Currency.getInstance(CURRENCY);

    @Override
    public String id() {
        return PARSER_ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        return DocumentLines.of(document).stream().anyMatch(line -> text(line).startsWith(HEADER));
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        List<NumberedLine> lines = DocumentLines.of(document);
        String number = null;
        StatementPeriod period = null;
        SourcedMoney opening = null;
        SourcedMoney closing = null;
        List<Transaction> transactions = new ArrayList<>();
        for (NumberedLine line : lines) {
            String text = text(line);
            SourceRef source = new SourceRef(document.sha256(), line.page(), line.number());
            if (text.startsWith(LABEL_ACCOUNT)) {
                number = text.substring(LABEL_ACCOUNT.length()).strip();
            } else if (text.startsWith(LABEL_PERIOD)) {
                period = period(text.substring(LABEL_PERIOD.length()), line);
            } else if (text.startsWith(LABEL_OPENING)) {
                opening = new SourcedMoney(money(text.substring(LABEL_OPENING.length()), line), source);
            } else if (text.startsWith(LABEL_CLOSING)) {
                closing = new SourcedMoney(money(text.substring(LABEL_CLOSING.length()), line), source);
            } else if (looksLikeRow(text)) {
                transactions.add(row(text, source, line));
            }
        }
        require(number, LABEL_ACCOUNT);
        require(period, LABEL_PERIOD);
        require(opening, LABEL_OPENING);
        require(closing, LABEL_CLOSING);
        Money movements = transactions.stream().map(Transaction::amount).reduce(Money.zero(MONEY_CURRENCY), Money::plus);
        Money computed = opening.money().plus(movements);
        if (computed.amount().compareTo(closing.money().amount()) != 0) {
            throw new StatementReconciliationException(Check.CLOSING_BALANCE, closing.source(), closing.money(), computed);
        }
        Money credits = transactions.stream().map(Transaction::amount).filter(m -> m.amount().signum() > 0)
                .reduce(Money.zero(MONEY_CURRENCY), Money::plus);
        Money debits = transactions.stream().map(Transaction::amount).filter(m -> m.amount().signum() < 0)
                .reduce(Money.zero(MONEY_CURRENCY), Money::plus);
        AccountStatementSummary summary = new AccountStatementSummary(new SourcedMoney(credits, closing.source()),
                new SourcedMoney(debits.negate(), closing.source()), Optional.empty(), Optional.empty(),
                Optional.empty(), Optional.empty());
        Account account = Account.identify(new Institution(INSTITUTION_CODE), AccountKind.SAVINGS, number);
        return List.of(new AccountStatement(document.sha256(), account, period, opening, closing, transactions, summary,
                ReconciliationStatus.RECONCILED));
    }

    private static String text(NumberedLine line) {
        return line.text().words().stream().map(TextWord::text).collect(Collectors.joining(" "));
    }

    private static boolean looksLikeRow(String text) {
        return text.length() > 10 && text.charAt(4) == '-' && text.charAt(7) == '-';
    }

    private static Transaction row(String text, SourceRef source, NumberedLine line) {
        int firstSpace = text.indexOf(' ');
        int lastSpace = text.lastIndexOf(' ');
        if (firstSpace < 0 || lastSpace <= firstSpace) {
            throw new StatementParseException("invalidRow", line.page(), line.number());
        }
        LocalDate date = date(text.substring(0, firstSpace), line);
        Money amount = money(text.substring(lastSpace + 1), line);
        String description = text.substring(firstSpace + 1, lastSpace).strip();
        TransactionType type = amount.amount().signum() > 0 ? TransactionType.OTHER_INCOME : TransactionType.PURCHASE;
        return new Transaction(date, amount, description, type, Optional.empty(), Optional.empty(), source);
    }

    private static StatementPeriod period(String text, NumberedLine line) {
        String[] parts = text.strip().split(" to ");
        if (parts.length != 2) {
            throw new StatementParseException("invalidPeriod", line.page(), line.number());
        }
        return new StatementPeriod(date(parts[0].strip(), line), date(parts[1].strip(), line));
    }

    private static LocalDate date(String text, NumberedLine line) {
        try {
            return LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static Money money(String text, NumberedLine line) {
        try {
            return new Money(new BigDecimal(text.strip()), MONEY_CURRENCY);
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    private static void require(Object value, String label) {
        if (value == null) {
            throw new StatementParseException("missingLabel", 0, 0, Map.of("label", label.strip()));
        }
    }
}
