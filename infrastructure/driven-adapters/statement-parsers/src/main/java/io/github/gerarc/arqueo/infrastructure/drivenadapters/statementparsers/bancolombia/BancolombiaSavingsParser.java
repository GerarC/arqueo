package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
import io.github.gerarc.arqueo.domain.extraction.model.ExtractedDocument;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.LineGrouper;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.AmountParser;
import io.github.gerarc.arqueo.domain.shared.utils.PartialDateResolver;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException.Check;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatement;
import io.github.gerarc.arqueo.domain.statement.model.AccountStatementSummary;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.SourceDocument;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.domain.statement.spi.StatementParser;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Currency;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    public static final String ID = "bancolombia-savings";

    private static final Institution INSTITUTION = new Institution("bancolombia");
    private static final Locale AMOUNT_LOCALE = Locale.US;
    private static final Currency COP = Currency.getInstance("COP");
    private static final DateTimeFormatter PERIOD_DATE = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ROOT);
    private static final Pattern ROW_DATE = Pattern.compile("(\\d{1,2})/(\\d{2})");
    private static final Pattern DIGITS = Pattern.compile("\\d+");

    // Literals printed in the Bancolombia savings account statement; matched ignoring accents and case.
    private static final String TITLE = "ESTADO DE CUENTA";
    private static final String PRODUCT = "CUENTA DE AHORROS";
    private static final String PERIOD_FROM_LABEL = "DESDE:";
    private static final String PERIOD_TO_LABEL = "HASTA:";
    private static final String ACCOUNT_NUMBER_LABEL = "NÚMERO";
    private static final String OPENING_BALANCE_LABEL = "SALDO ANTERIOR";
    private static final String TOTAL_CREDITS_LABEL = "TOTAL ABONOS";
    private static final String TOTAL_DEBITS_LABEL = "TOTAL CARGOS";
    private static final String CLOSING_BALANCE_LABEL = "SALDO ACTUAL";
    private static final String INTEREST_PAID_LABEL = "VALOR INTERESES PAGADOS";
    private static final String WITHHOLDING_LABEL = "RETEFUENTE";
    private static final String END_OF_STATEMENT_LABEL = "FIN ESTADO DE CUENTA";
    private static final String FOOTER_LABEL = "DCF:";
    private static final String PAGE_LABEL = "PÁGINA:";
    private static final String BANK_NAME = "BANCOLOMBIA";
    private static final String HEADER_DATE = "FECHA";
    private static final String HEADER_DESCRIPTION = "DESCRIPCIÓN";
    private static final String HEADER_BRANCH = "SUCURSAL";
    private static final String HEADER_DOCUMENT = "DCTO.";
    private static final String HEADER_VALUE = "VALOR";
    private static final String HEADER_BALANCE = "SALDO";

    private static final String KEY_TITLE = TextNormalizer.key(TITLE);
    private static final String KEY_PRODUCT = TextNormalizer.key(PRODUCT);
    private static final String KEY_PERIOD_FROM = TextNormalizer.key(PERIOD_FROM_LABEL);
    private static final String KEY_PERIOD_TO = TextNormalizer.key(PERIOD_TO_LABEL);
    private static final String KEY_ACCOUNT_NUMBER = TextNormalizer.key(ACCOUNT_NUMBER_LABEL);
    private static final String KEY_END = TextNormalizer.key(END_OF_STATEMENT_LABEL);
    private static final String KEY_FOOTER = TextNormalizer.key(FOOTER_LABEL);
    private static final String KEY_PAGE = TextNormalizer.key(PAGE_LABEL);
    private static final String KEY_BANK = TextNormalizer.key(BANK_NAME);
    private static final List<String> HEADER_KEYS = List.of(HEADER_DATE, HEADER_DESCRIPTION, HEADER_BRANCH,
            HEADER_DOCUMENT, HEADER_VALUE, HEADER_BALANCE).stream().map(TextNormalizer::key).toList();

    /** x from which the right-hand block of the summary box starts; the left block is to its left. */
    private static final double SUMMARY_RIGHT_BLOCK_X = 325.0;
    /** How far to the left of a header a number in its column may start (right-aligned numbers vary). */
    private static final double COLUMN_MARGIN = 8.0;
    /** Words this close (or closer) to the left of the SUCURSAL header already belong to that column. */
    private static final double BRANCH_ZONE_MARGIN = 20.0;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public boolean supports(ExtractedDocument document) {
        boolean title = false;
        boolean product = false;
        boolean header = false;
        boolean footer = false;
        for (Line line : linesOf(document)) {
            String key = keyOf(line.text());
            title |= key.contains(KEY_TITLE);
            product |= key.contains(KEY_PRODUCT);
            header |= isHeader(line.text());
            footer |= key.startsWith(KEY_FOOTER) && key.contains(KEY_BANK);
        }
        return title && product && header && footer;
    }

    @Override
    public SourceDocument parse(ExtractedDocument document) {
        String sha = document.sha256();
        List<Line> lines = linesOf(document);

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
                new AccountStatementSummary(credits, debits, interestPaid, withholding),
                ReconciliationStatus.RECONCILED);
    }

    // ---------------------------------------------------------------- header

    private static StatementPeriod readPeriod(List<Line> lines) {
        for (Line line : lines) {
            List<TextWord> words = line.text().words();
            Optional<TextWord> from = wordAfter(words, KEY_PERIOD_FROM);
            Optional<TextWord> to = wordAfter(words, KEY_PERIOD_TO);
            if (from.isPresent() && to.isPresent()) {
                try {
                    return new StatementPeriod(LocalDate.parse(from.get().text(), PERIOD_DATE),
                            LocalDate.parse(to.get().text(), PERIOD_DATE));
                } catch (DateTimeParseException | IllegalArgumentException e) {
                    throw new StatementParseException("invalidPeriod", line.page(), line.number());
                }
            }
        }
        throw new StatementParseException("periodNotFound", 0, 0);
    }

    private static Account readAccount(List<Line> lines) {
        for (Line line : lines) {
            for (TextWord word : line.text().words()) {
                if (word.x() >= SUMMARY_RIGHT_BLOCK_X && keyOf(word).equals(KEY_ACCOUNT_NUMBER)) {
                    String number = wordAfter(line.text().words(), KEY_ACCOUNT_NUMBER).map(TextWord::text).orElse("");
                    if (!DIGITS.matcher(number).matches()) {
                        throw new StatementParseException("invalidAccountNumber", line.page(), line.number());
                    }
                    String last4 = number.substring(Math.max(0, number.length() - 4));
                    return new Account(INSTITUTION, AccountKind.SAVINGS, last4,
                            sha256Hex(INSTITUTION.code() + ":" + number));
                }
            }
        }
        throw new StatementParseException("accountNumberNotFound", 0, 0);
    }

    // ---------------------------------------------------------------- summary box

    private static SourcedMoney requiredFigure(List<Line> lines, String sha, String label, boolean leftBlock) {
        return figure(lines, sha, label, leftBlock).orElseThrow(() ->
                new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", label)));
    }

    /** Finds {@code label} in the left or right block of the summary box and reads the amount after it. */
    private static Optional<SourcedMoney> figure(List<Line> lines, String sha, String label, boolean leftBlock) {
        List<String> labelKeys = List.of(label.split(" ")).stream().map(TextNormalizer::key).toList();
        for (Line line : lines) {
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

    // ---------------------------------------------------------------- movements

    private record Columns(double branchX, double valueX, double balanceX) {
    }

    private List<Transaction> readTransactions(ExtractedDocument document, StatementPeriod period) {
        String sha = document.sha256();
        List<Transaction> transactions = new ArrayList<>();
        boolean endFound = false;
        int lastPage = 0;
        for (PageContent page : document.pages()) {
            List<Line> lines = linesOfPage(page);
            int headerIndex = indexOfHeader(lines);
            if (headerIndex < 0) {
                continue;
            }
            lastPage = page.pageNumber();
            Columns columns = columnsOf(lines.get(headerIndex).text());
            for (Line line : lines.subList(headerIndex + 1, lines.size())) {
                String key = keyOf(line.text());
                if (key.startsWith(KEY_FOOTER) || key.startsWith(KEY_PAGE)) {
                    continue;
                }
                if (endFound) {
                    throw new StatementParseException("contentAfterEnd", line.page(), line.number());
                }
                if (key.startsWith(KEY_END)) {
                    endFound = true;
                    continue;
                }
                TextWord first = line.text().words().get(0);
                if (ROW_DATE.matcher(first.text()).matches() && first.x() < columns.branchX()) {
                    transactions.add(readRow(line, columns, period, sha));
                } else {
                    throw new StatementParseException("unrecognizedLine", line.page(), line.number());
                }
            }
        }
        if (!endFound) {
            throw new StatementParseException("endOfStatementMissing", lastPage, 0);
        }
        return transactions;
    }

    private static Transaction readRow(Line line, Columns columns, StatementPeriod period, String sha) {
        List<TextWord> words = line.text().words();
        Matcher date = ROW_DATE.matcher(words.get(0).text());
        date.matches();
        LocalDate resolved;
        try {
            resolved = PartialDateResolver.resolve(Integer.parseInt(date.group(1)), Integer.parseInt(date.group(2)),
                    period.from(), period.to());
        } catch (DomainException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }

        List<String> description = new ArrayList<>();
        TextWord value = null;
        TextWord balance = null;
        for (TextWord word : words.subList(1, words.size())) {
            if (word.x() >= columns.valueX() - COLUMN_MARGIN) {
                if (!AmountParser.isAmount(word.text(), AMOUNT_LOCALE)) {
                    throw new StatementParseException("unexpectedWordInAmountZone", line.page(), line.number());
                }
                if (word.x() < columns.balanceX() - COLUMN_MARGIN) {
                    if (value != null) {
                        throw new StatementParseException("duplicateValue", line.page(), line.number());
                    }
                    value = word;
                } else {
                    if (balance != null) {
                        throw new StatementParseException("duplicateBalance", line.page(), line.number());
                    }
                    balance = word;
                }
            } else if (word.x() >= columns.branchX() - BRANCH_ZONE_MARGIN) {
                throw new StatementParseException("unexpectedWordInBranchZone", line.page(), line.number());
            } else {
                description.add(word.text());
            }
        }
        if (value == null || balance == null) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (description.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        return new Transaction(resolved, money(value.text(), line.page(), line.number()),
                String.join(" ", description), TransactionType.UNCLASSIFIED, Optional.empty(),
                Optional.of(money(balance.text(), line.page(), line.number())),
                new SourceRef(sha, line.page(), line.number()));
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

    private record Line(int page, int number, TextLine text) {
    }

    private static List<Line> linesOf(ExtractedDocument document) {
        List<Line> lines = new ArrayList<>();
        for (PageContent page : document.pages()) {
            lines.addAll(linesOfPage(page));
        }
        return lines;
    }

    private static List<Line> linesOfPage(PageContent page) {
        List<TextLine> grouped = LineGrouper.group(page.words());
        List<Line> lines = new ArrayList<>(grouped.size());
        for (int i = 0; i < grouped.size(); i++) {
            lines.add(new Line(page.pageNumber(), i + 1, grouped.get(i)));
        }
        return lines;
    }

    private static int indexOfHeader(List<Line> lines) {
        for (int i = 0; i < lines.size(); i++) {
            if (isHeader(lines.get(i).text())) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isHeader(TextLine line) {
        List<String> keys = line.words().stream().map(BancolombiaSavingsParser::keyOf).toList();
        return keys.containsAll(HEADER_KEYS);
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
        return TextNormalizer.key(line.words().stream().map(TextWord::text).toList());
    }

    private static String stripCurrencySymbol(String text) {
        return text.startsWith("$") ? text.substring(1) : text;
    }

    private static Money money(String text, int page, int line) {
        try {
            return new Money(AmountParser.parse(text, AMOUNT_LOCALE), COP);
        } catch (DomainException | IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", page, line);
        }
    }

    private static String sha256Hex(String text) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is required by the Java platform", e);
        }
    }
}
