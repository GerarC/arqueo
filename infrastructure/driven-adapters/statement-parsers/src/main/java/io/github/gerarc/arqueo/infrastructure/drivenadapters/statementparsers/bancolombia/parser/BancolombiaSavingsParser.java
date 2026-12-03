package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.parser;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.AMOUNT_LOCALE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.CLOSING_BALANCE_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.DIGITS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.HEADER_BALANCE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.HEADER_BRANCH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.HEADER_KEYS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.HEADER_VALUE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.INTEREST_PAID_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_ACCOUNT_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_AUDITOR_NOTE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_BANK;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_END;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_FOOTER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_PAGE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_PERIOD_FROM;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_PERIOD_TO;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_PRODUCT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.KEY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.OPENING_BALANCE_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.PARSER_ID;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.PERIOD_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.ROW_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.SUMMARY_RIGHT_BLOCK_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.TOTAL_CREDITS_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.TOTAL_DEBITS_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaSavingsParserConstants.WITHHOLDING_LABEL;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.shared.utils.PartialDateResolver;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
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
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Columns;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.SavingsRowCells;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.stream.Stream;

/**
 * Strategy for the quarterly statement of a Bancolombia savings account (ADR 0012).
 *
 * <p>Layout facts it relies on (found with the extraction diagnostic): US-style amounts; dates as
 * {@code d/MM} without year, resolved against the {@code DESDE/HASTA} period; the value and balance columns
 * are right-aligned under headers that are not, so columns are told apart by the left edge of the VALOR and
 * SALDO headers; a summary box on the first page; and a {@code FIN ESTADO DE CUENTA} marker after the last
 * movement. Anything outside that layout fails loudly instead of being dropped.
 *
 * <p>Reconciliation is mandatory: every row balance, the closing balance, both totals and the balance
 * equation must match before a statement is returned.
 */
public final class BancolombiaSavingsParser implements StatementParser {

    private final System.Logger log = System.getLogger(BancolombiaSavingsParser.class.getName());

    @Override
    public String id() {
        return PARSER_ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean title = false;
        boolean product = false;
        boolean header = false;
        boolean footer = false;
        for (NumberedLine line : DocumentLines.of(document)) {
            String key = keyOf(line.text());
            title |= key.contains(KEY_TITLE);
            product |= key.contains(KEY_PRODUCT);
            header |= isHeader(line.text());
            // Older statements close each page with "DCF: ... BANCOLOMBIA"; newer ones have no footer, only the end marker.
            footer |= (key.startsWith(KEY_FOOTER) && key.contains(KEY_BANK)) || key.startsWith(KEY_END);
        }
        return title && product && header && footer;
    }

    @Override
    public List<Statement> parse(ExtractedDocument document) {
        log.log(System.Logger.Level.DEBUG, "Parser {0} started, {1} pages", "BancolombiaSavingsParser", document.pages().size());
        List<Statement> result = List.of(parseStatement(document));
        log.log(System.Logger.Level.DEBUG, "Parser {0} finished, {1} statements", "BancolombiaSavingsParser", result.size());
        return result;
    }

    private Statement parseStatement(ExtractedDocument document) {
        String sha = document.sha256();
        List<NumberedLine> lines = DocumentLines.of(document);

        StatementPeriod period = readPeriod(lines);
        Account account = readAccount(lines);
        SourcedMoney opening = requiredFigure(lines, sha, OPENING_BALANCE_LABEL, true);
        SourcedMoney credits = requiredFigure(lines, sha, TOTAL_CREDITS_LABEL, true);
        SourcedMoney debits = requiredFigure(lines, sha, TOTAL_DEBITS_LABEL, true);
        SourcedMoney closing = requiredFigure(lines, sha, CLOSING_BALANCE_LABEL, true);
        Optional<SourcedMoney> interestPaid = figure(lines, sha, INTEREST_PAID_LABEL, false);
        Optional<SourcedMoney> withholding = figure(lines, sha, WITHHOLDING_LABEL, false);

        List<Transaction> transactions = readTransactions(document, period);
        reconcile(opening, credits, debits, closing, transactions);

        return new AccountStatement(sha, account, period, opening, closing, transactions,
                new AccountStatementSummary(credits, debits, interestPaid, withholding,
                        Optional.empty(), Optional.empty()),
                ReconciliationStatus.RECONCILED);
    }

    // ---------------------------------------------------------------- header

    private static StatementPeriod readPeriod(List<NumberedLine> lines) {
        for (NumberedLine line : lines) {
            List<TextWord> words = line.text().words();
            Optional<TextWord> from = wordAfter(words, KEY_PERIOD_FROM);
            Optional<TextWord> to = wordAfter(words, KEY_PERIOD_TO);
            if (from.isPresent() && to.isPresent()) {
                try {
                    return new StatementPeriod(LocalDate.parse(from.get().text(), PERIOD_DATE),
                            LocalDate.parse(to.get().text(), PERIOD_DATE));
                } catch (DateTimeParseException | IllegalArgumentException _) {
                    throw new StatementParseException("invalidPeriod", line.page(), line.number());
                }
            }
        }
        throw new StatementParseException("periodNotFound", 0, 0);
    }

    private static Account readAccount(List<NumberedLine> lines) {
        for (NumberedLine line : lines) {
            for (TextWord word : line.text().words()) {
                if (word.x() >= SUMMARY_RIGHT_BLOCK_X && keyOf(word).equals(KEY_ACCOUNT_NUMBER)) {
                    String number = wordAfter(line.text().words(), KEY_ACCOUNT_NUMBER).map(TextWord::text).orElse("");
                    if (!DIGITS.matcher(number).matches()) {
                        throw new StatementParseException("invalidAccountNumber", line.page(), line.number());
                    }
                    return Account.identify(INSTITUTION, AccountKind.SAVINGS, number);
                }
            }
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    // ---------------------------------------------------------------- summary box

    private static SourcedMoney requiredFigure(List<NumberedLine> lines, String sha, String label, boolean leftBlock) {
        return figure(lines, sha, label, leftBlock).orElseThrow(() ->
                new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", label)));
    }

    /** Finds {@code label} in the left or right block of the summary box and reads the amount after it. */
    private static Optional<SourcedMoney> figure(List<NumberedLine> lines, String sha, String label, boolean leftBlock) {
        List<String> labelKeys = Stream.of(label.split(" ")).map(TextNormalizer::key).toList();
        for (NumberedLine line : lines) {
            List<TextWord> block = line.text().words().stream()
                    .filter(word -> (word.x() < SUMMARY_RIGHT_BLOCK_X) == leftBlock)
                    .toList();
            int at = indexOfSequence(block, labelKeys);
            if (at < 0) {
                continue;
            }
            for (int i = at + labelKeys.size(); i < block.size(); i++) {
                String text = stripCurrencySymbol(block.get(i).text());
                if (!text.isEmpty() && AmountParser.isAmount(text, AMOUNT_LOCALE)) {
                    return Optional.of(new SourcedMoney(money(text, line.page(), line.number()),
                            new SourceRef(sha, line.page(), line.number())));
                }
            }
            throw new StatementParseException("summaryAmountMissing", line.page(), line.number(),
                    Map.of("field", label));
        }
        return Optional.empty();
    }

    private List<Transaction> readTransactions(ExtractedDocument document, StatementPeriod period) {
        String sha = document.sha256();
        List<Transaction> transactions = new ArrayList<>();
        boolean endFound = false;
        int lastPage = 0;
        for (PageContent page : document.pages()) {
            List<NumberedLine> lines = DocumentLines.ofPage(page);
            int headerIndex = indexOfHeader(lines);
            if (headerIndex >= 0) {
                lastPage = page.pageNumber();
                Columns columns = columnsOf(lines.get(headerIndex).text());
                for (NumberedLine line : bodyLines(lines, headerIndex)) {
                    endFound = readBodyLine(line, columns, period, sha, transactions, endFound);
                }
            }
        }
        if (!endFound) {
            throw new StatementParseException("endOfStatementMissing", lastPage, 0);
        }
        return transactions;
    }

    /** The lines under the header that carry content: page footers, page counters and the auditor note are skipped. */
    private static List<NumberedLine> bodyLines(List<NumberedLine> lines, int headerIndex) {
        return lines.subList(headerIndex + 1, lines.size()).stream()
                .filter(line -> {
                    String key = keyOf(line.text());
                    return !(key.startsWith(KEY_FOOTER) || key.startsWith(KEY_PAGE)
                            || key.startsWith(KEY_AUDITOR_NOTE));
                })
                .toList();
    }

    /** Reads one content line: the end marker or a movement row. Returns whether the end marker has been seen. */
    private static boolean readBodyLine(NumberedLine line, Columns columns, StatementPeriod period, String sha,
            List<Transaction> transactions, boolean endFound) {
        if (endFound) {
            throw new StatementParseException("contentAfterEnd", line.page(), line.number());
        }
        if (keyOf(line.text()).startsWith(KEY_END)) {
            return true;
        }
        TextWord first = line.text().words().getFirst();
        if (!ROW_DATE.matcher(first.text()).matches() || first.x() >= columns.branchX()) {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        transactions.add(readRow(line, columns, period, sha));
        return false;
    }

    private static Transaction readRow(NumberedLine line, Columns columns, StatementPeriod period, String sha) {
        List<TextWord> words = line.text().words();
        LocalDate resolved = resolveDate(words.getFirst().text(), line, period);
        SavingsRowCells cells = new SavingsRowCells();
        for (TextWord word : words.subList(1, words.size())) {
            cells.accept(word, columns, line);
        }
        cells.requireComplete(line);
        return new Transaction(resolved, money(cells.value().text(), line.page(), line.number()),
                cells.description(), TransactionType.UNCLASSIFIED, Optional.empty(),
                Optional.of(money(cells.balance().text(), line.page(), line.number())),
                new SourceRef(sha, line.page(), line.number()));
    }

    /** The year-less {@code d/MM} date of a row, placed inside the statement period. */
    private static LocalDate resolveDate(String text, NumberedLine line, StatementPeriod period) {
        Matcher date = ROW_DATE.matcher(text);
        if (!date.matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        try {
            return PartialDateResolver.resolve(Integer.parseInt(date.group(1)), Integer.parseInt(date.group(2)),
                    period.from(), period.to());
        } catch (DomainException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static Columns columnsOf(TextLine header) {
        double branch = xOfHeader(header, HEADER_BRANCH);
        double value = xOfHeader(header, HEADER_VALUE);
        double balance = xOfHeader(header, HEADER_BALANCE);
        return new Columns(branch, value, balance);
    }

    private static double xOfHeader(TextLine header, String label) {
        String key = TextNormalizer.key(label);
        return header.words().stream().filter(word -> keyOf(word).equals(key)).findFirst().orElseThrow().x();
    }

    // ---------------------------------------------------------------- reconciliation

    /** "Expected" is what the rows imply; "actual" is what the document prints. */
    private static void reconcile(SourcedMoney opening, SourcedMoney credits, SourcedMoney debits,
            SourcedMoney closing, List<Transaction> transactions) {
        Money running = opening.money();
        Money sumCredits = Money.zero(COP);
        Money sumDebits = Money.zero(COP);
        for (Transaction transaction : transactions) {
            Money expected = running.plus(transaction.amount());
            Money printed = transaction.balanceAfter().orElseThrow();
            if (!expected.equals(printed)) {
                throw new StatementReconciliationException(Check.RUNNING_BALANCE, transaction.source(), expected,
                        printed);
            }
            running = printed;
            if (transaction.amount().signum() > 0) {
                sumCredits = sumCredits.plus(transaction.amount());
            } else {
                sumDebits = sumDebits.plus(transaction.amount().negate());
            }
        }
        if (!running.equals(closing.money())) {
            throw new StatementReconciliationException(Check.CLOSING_BALANCE, closing.source(), running,
                    closing.money());
        }
        if (!sumCredits.equals(credits.money())) {
            throw new StatementReconciliationException(Check.TOTAL_CREDITS, credits.source(), sumCredits,
                    credits.money());
        }
        if (!sumDebits.equals(debits.money())) {
            throw new StatementReconciliationException(Check.TOTAL_DEBITS, debits.source(), sumDebits,
                    debits.money());
        }
        Money equation = opening.money().plus(credits.money()).minus(debits.money());
        if (!equation.equals(closing.money())) {
            throw new StatementReconciliationException(Check.BALANCE_EQUATION, closing.source(), equation,
                    closing.money());
        }
    }

    // ---------------------------------------------------------------- helpers

    private static int indexOfHeader(List<NumberedLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            if (isHeader(lines.get(i).text())) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isHeader(TextLine line) {
        List<String> keys = line.words().stream().map(BancolombiaSavingsParser::keyOf).toList();
        return new HashSet<>(keys).containsAll(HEADER_KEYS);
    }

    private static Optional<TextWord> wordAfter(List<TextWord> words, String labelKey) {
        for (int i = 0; i < words.size() - 1; i++) {
            if (keyOf(words.get(i)).equals(labelKey)) {
                return Optional.of(words.get(i + 1));
            }
        }
        return Optional.empty();
    }

    private static int indexOfSequence(List<TextWord> words, List<String> keys) {
        for (int i = 0; i + keys.size() <= words.size(); i++) {
            boolean all = true;
            for (int j = 0; j < keys.size() && all; j++) {
                all = keyOf(words.get(i + j)).equals(keys.get(j));
            }
            if (all) {
                return i;
            }
        }
        return -1;
    }

    private static String keyOf(TextWord word) {
        return TextNormalizer.key(word.text());
    }

    private static String keyOf(TextLine line) {
        return DocumentLines.key(line);
    }

    private static String stripCurrencySymbol(String text) {
        return text.startsWith("$") ? text.substring(1) : text;
    }

    private static Money money(String text, int page, int line) {
        try {
            return new Money(AmountParser.parse(text, AMOUNT_LOCALE), COP);
        } catch (DomainException | IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", page, line);
        }
    }

}
