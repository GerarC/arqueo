package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.CASH_AMOUNTS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.CASH_ROW_START;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.CASH_ROW_START_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.EQUITY_AMOUNTS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.EQUITY_ROW_START_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.FIGURE_LABELS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.FUND_NAME_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.INSTITUTION;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_AVAILABLE_CASH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_DE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_FIELD;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_TITLE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_TOTAL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.KEY_TRUST;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.LAST4;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.LAST4_MASK;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.MONEY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.MONTHS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.PESOS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.QUANTITY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.ROW_DATE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.ROW_FORMAT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SECTION_AMOUNT_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SECTION_LABEL_MAX_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SECTION_LABEL_REGION_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SUMMARY_AMOUNT_MIN_X;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SUMMARY_FIELD_MISSING;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.SUMMARY_NOT_FOUND;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.TRUST_NUMBER;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.UNRECOGNIZED_SUMMARY_LINE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.UNSUPPORTED_FIGURE;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.UNSUPPORTED_WHEN_NOT_ZERO;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.VALUE_LINE_REACH;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.utils.constants.AcciValPortfolioPagesConstants.YEAR;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.PageContent;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException;
import io.github.gerarc.arqueo.domain.statement.model.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.CashAccount;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.DatedLine;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Detail;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.FundRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Section;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accival.model.Token;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Reads the portfolio summary page (portrait) and the detail page (landscape) of the Acciones y Valores unified
 * statement into a {@link PortfolioSnapshot}. The investor block of the summary page and the holder name printed in
 * each cash account row are personal and are never read or kept; the trust numbers are used only for the cross
 * check against the fund pages and are never stored.
 *
 * <p>The left and right blocks of a page share heights, so a value may sit on a physical line below its label: the
 * next few lines are always searched, and the cells of a table row are read as one stream of words that ends at
 * the next row, so a value is never taken from another row.
 */
public final class AcciYValPortfolioPages {

    // Header cells of the detail tables.
    private static final List<String> CASH_HEADER = keys("Cuenta", "Saldo", "Disponible", "Canje", "Bloqueado");
    private static final List<String> EQUITY_HEADER = keys("Nemotecnico", "Cantidad", "Precio", "Valoración");
    private static final List<String> FUND_HEADER = keys("Fideicomiso", "Saldo");

    private AcciYValPortfolioPages() {
    }

    /**
     * Builds the reconciled snapshot.
     *
     * @param pages the pages of the document
     * @param sha   hash of the source file
     * @param funds the statements already read from the fund pages, for the cross check
     */
    public static PortfolioSnapshot read(List<PageContent> pages, String sha, List<FundStatement> funds) {
        List<NumberedLine> summary = null;
        List<NumberedLine> detail = null;
        for (PageContent page : pages) {
            List<NumberedLine> lines = DocumentLines.ofPage(page);
            if (summary == null && pageHas(lines, KEY_TITLE, KEY_TOTAL)) {
                summary = lines;
            } else if (detail == null && pageHas(lines, KEY_AVAILABLE_CASH, KEY_TRUST)) {
                detail = lines;
            }
        }
        if (summary == null || detail == null) {
            throw new StatementParseException(SUMMARY_NOT_FOUND, 0, 0);
        }
        Map<PortfolioFigure, SourcedMoney> figures = new EnumMap<>(PortfolioFigure.class);
        LocalDate asOf = readSummary(summary, sha, figures);
        Detail read = readDetail(detail, sha);
        List<PortfolioPosition> positions = new ArrayList<>();
        CashAccount cash = read.cash();
        positions.add(new PortfolioPosition(PositionKind.CASH_ACCOUNT,
                LAST4_MASK + cash.code().substring(Math.max(0, cash.code().length() - LAST4)), Optional.empty(),
                Optional.empty(), Optional.empty(), cash.total(), cash.source()));
        positions.addAll(read.equities());
        for (FundRow fund : read.funds()) {
            positions.add(new PortfolioPosition(PositionKind.FUND, fund.name(), Optional.empty(), Optional.empty(),
                    Optional.empty(), fund.balance(), fund.source()));
        }
        reconcile(figures, read, funds);
        Account account = Account.identify(INSTITUTION, AccountKind.BROKERAGE, cash.code());
        return new PortfolioSnapshot(sha, account, new StatementPeriod(asOf.withDayOfMonth(1), asOf), asOf, figures,
                positions, ReconciliationStatus.RECONCILED);
    }

    private static boolean pageHas(List<NumberedLine> lines, String... keys) {
        List<String> missing = new ArrayList<>(List.of(keys));
        for (NumberedLine line : lines) {
            String key = DocumentLines.key(line.text());
            missing.removeIf(key::contains);
        }
        return missing.isEmpty();
    }

    private static LocalDate readSummary(List<NumberedLine> lines, String sha,
            Map<PortfolioFigure, SourcedMoney> figures) {
        DatedLine dated = findSummaryDate(lines);
        boolean[] used = new boolean[lines.size()];
        for (int i = dated.line() + 1; i < lines.size(); i++) {
            if (!used[i]) {
                readSummaryLine(lines, i, used, figures, sha);
            }
        }
        checkSummaryFigures(figures);
        return dated.date();
    }

    /** The date printed within a few lines under the title. */
    private static DatedLine findSummaryDate(List<NumberedLine> lines) {
        int title = titleLine(lines);
        int last = Math.min(lines.size() - 1, title + VALUE_LINE_REACH);
        for (int j = title + 1; j <= last; j++) {
            LocalDate date = findDate(lines.get(j));
            if (date != null) {
                return new DatedLine(date, j);
            }
        }
        throw new StatementParseException(SUMMARY_NOT_FOUND, 0, 0);
    }

    /** A line is either "label $ amount" or a label alone with its amount on one of the next lines. */
    private static void readSummaryLine(List<NumberedLine> lines, int index, boolean[] used,
            Map<PortfolioFigure, SourcedMoney> figures, String sha) {
        NumberedLine line = lines.get(index);
        List<TextWord> words = line.text().words();
        int marker = indexOfPesos(words);
        if (marker >= 0) {
            readInlineAmount(words, marker, line, figures, sha);
        } else {
            readStackedAmount(lines, index, used, figures, sha);
        }
    }

    private static void readInlineAmount(List<TextWord> words, int marker, NumberedLine line,
            Map<PortfolioFigure, SourcedMoney> figures, String sha) {
        String label = TextNormalizer.key(words.subList(0, marker).stream().map(TextWord::text).toList());
        if (label.isEmpty()) {
            return;
        }
        PortfolioFigure figure = FIGURE_LABELS.get(label);
        if (figure == null) {
            throw new StatementParseException(UNRECOGNIZED_SUMMARY_LINE, line.page(), line.number());
        }
        put(figures, figure, summaryAmount(words, marker, line), line, sha);
    }

    private static void readStackedAmount(List<NumberedLine> lines, int index, boolean[] used,
            Map<PortfolioFigure, SourcedMoney> figures, String sha) {
        List<TextWord> words = lines.get(index).text().words();
        PortfolioFigure figure = FIGURE_LABELS.get(TextNormalizer.key(words.stream().map(TextWord::text).toList()));
        int amountLine = figure == null ? -1 : findAmountLine(lines, index, used);
        if (amountLine >= 0) {
            used[amountLine] = true;
            NumberedLine line = lines.get(amountLine);
            put(figures, figure, summaryAmount(line.text().words(), 0, line), line, sha);
        }
    }

    /** The first unused line among the next few that starts with "$" at the right of the box; -1 when none. */
    private static int findAmountLine(List<NumberedLine> lines, int from, boolean[] used) {
        int last = Math.min(lines.size() - 1, from + VALUE_LINE_REACH);
        for (int j = from + 1; j <= last; j++) {
            List<TextWord> next = lines.get(j).text().words();
            if (!used[j] && indexOfPesos(next) == 0 && next.getFirst().x() >= SUMMARY_AMOUNT_MIN_X) {
                return j;
            }
        }
        return -1;
    }

    private static void checkSummaryFigures(Map<PortfolioFigure, SourcedMoney> figures) {
        for (PortfolioFigure figure : PortfolioFigure.values()) {
            if (!figures.containsKey(figure)) {
                throw new StatementParseException(SUMMARY_FIELD_MISSING, 0, 0, Map.of(KEY_FIELD, figure.name()));
            }
        }
        for (PortfolioFigure figure : UNSUPPORTED_WHEN_NOT_ZERO) {
            SourcedMoney value = figures.get(figure);
            if (value.money().signum() != 0) {
                throw new StatementParseException(UNSUPPORTED_FIGURE, value.source().page(),
                        value.source().line(), Map.of(KEY_FIELD, figure.name()));
            }
        }
    }

    private static void put(Map<PortfolioFigure, SourcedMoney> figures, PortfolioFigure figure, Money amount,
            NumberedLine line, String sha) {
        if (figures.containsKey(figure)) {
            throw new StatementParseException(UNRECOGNIZED_SUMMARY_LINE, line.page(), line.number());
        }
        figures.put(figure, new SourcedMoney(amount, new SourceRef(sha, line.page(), line.number())));
    }

    /** The amount after the "$" word at {@code marker}; it must sit at the right of the box. */
    private static Money summaryAmount(List<TextWord> words, int marker, NumberedLine line) {
        if (marker + 1 >= words.size()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        TextWord number = words.get(marker + 1);
        if (number.x() < SUMMARY_AMOUNT_MIN_X) {
            throw new StatementParseException(UNRECOGNIZED_SUMMARY_LINE, line.page(), line.number());
        }
        return money(number.text(), line);
    }

    /** The date as "31 de Octubre 2026" words on the line, or null when the line has none. */
    private static LocalDate findDate(NumberedLine line) {
        List<TextWord> w = line.text().words();
        for (int i = 0; i + 3 < w.size(); i++) {
            if (DAY.matcher(w.get(i).text()).matches() && TextNormalizer.key(w.get(i + 1).text()).equals(KEY_DE)
                    && YEAR.matcher(w.get(i + 3).text()).matches()) {
                Integer month = MONTHS.get(TextNormalizer.key(w.get(i + 2).text()));
                if (month == null) {
                    throw new StatementParseException("invalidDate", line.page(), line.number());
                }
                try {
                    return LocalDate.of(Integer.parseInt(w.get(i + 3).text()), month,
                            Integer.parseInt(w.get(i).text()));
                } catch (DateTimeException _) {
                    throw new StatementParseException("invalidDate", line.page(), line.number());
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------- detail page

    private static Detail readDetail(List<NumberedLine> lines, String sha) {
        // Section lines: the label (words left of x 400) is exactly a section label, starting at the left margin.
        Map<Section, Integer> at = new EnumMap<>(Section.class);
        boolean[] consumed = new boolean[lines.size()];
        Map<Section, SourcedMoney> totals = new EnumMap<>(Section.class);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).text().words().getFirst().x() < SECTION_LABEL_MAX_X) {
                locateSection(lines, i, sha, at, consumed, totals);
            }
        }
        for (Section section : Section.values()) {
            if (!at.containsKey(section)) {
                throw new StatementParseException(SUMMARY_FIELD_MISSING, 0, 0,
                        Map.of(KEY_FIELD, section.figure.name()));
            }
        }
        CashAccount cash = singleCashAccount(
                cashAccounts(sectionTokens(lines, at, consumed, Section.CASH, CASH_HEADER), sha));
        List<PortfolioPosition> equities = equities(
                sectionTokens(lines, at, consumed, Section.EQUITY, EQUITY_HEADER), sha);
        List<FundRow> funds = funds(sectionTokens(lines, at, consumed, Section.FUNDS, FUND_HEADER), sha);
        return new Detail(totals, cash, equities, funds);
    }

    /** Records the section whose label the line is, with the total printed on it. */
    private static void locateSection(List<NumberedLine> lines, int index, String sha, Map<Section, Integer> at,
            boolean[] consumed, Map<Section, SourcedMoney> totals) {
        String key = TextNormalizer.key(lines.get(index).text().words().stream()
                .filter(w -> w.x() < SECTION_LABEL_REGION_X).map(TextWord::text).toList());
        for (Section section : Section.values()) {
            if (section.key.equals(key) && at.putIfAbsent(section, index) == null) {
                consumed[index] = true;
                totals.put(section, sectionTotal(lines, index, consumed, sha));
            }
        }
    }

    private static CashAccount singleCashAccount(List<CashAccount> accounts) {
        if (accounts.isEmpty()) {
            throw new StatementParseException("accountNumberNotFound", 0, 0);
        }
        if (accounts.size() > 1) {
            throw new StatementParseException(UNSUPPORTED_FIGURE, accounts.get(1).source().page(),
                    accounts.get(1).source().line(), Map.of(KEY_FIELD, "cashAccounts"));
        }
        return accounts.getFirst();
    }

    /** The "$ amount" of a section line, on the same line or on one of the next few (at the far right). */
    private static SourcedMoney sectionTotal(List<NumberedLine> lines, int at, boolean[] consumed, String sha) {
        int last = Math.min(lines.size() - 1, at + VALUE_LINE_REACH);
        for (int j = at; j <= last && (j == at || !consumed[j]); j++) {
            List<TextWord> words = lines.get(j).text().words();
            int pesos = sectionPesosIndex(words);
            if (pesos >= 0) {
                consumed[j] = consumed[j] || j > at;
                return new SourcedMoney(money(words.get(pesos + 1).text(), lines.get(j)),
                        new SourceRef(sha, lines.get(j).page(), lines.get(j).number()));
            }
        }
        throw new StatementParseException("missingAmount", lines.get(at).page(), lines.get(at).number());
    }

    /** Index of the first "$" at the far right that has a word after it; -1 when none. */
    private static int sectionPesosIndex(List<TextWord> words) {
        for (int k = 0; k + 1 < words.size(); k++) {
            if (words.get(k).text().equals(PESOS) && words.get(k).x() >= SECTION_AMOUNT_MIN_X) {
                return k;
            }
        }
        return -1;
    }

    /** The words of a section after its header line, up to the next section line; empty when there is no header. */
    private static List<Token> sectionTokens(List<NumberedLine> lines, Map<Section, Integer> at, boolean[] consumed,
            Section section, List<String> header) {
        int from = at.get(section) + 1;
        int to = lines.size();
        for (int other : at.values()) {
            if (other >= from) {
                to = Math.min(to, other);
            }
        }
        List<Token> tokens = new ArrayList<>();
        int headerLine = headerLine(lines, consumed, from, to, header);
        for (int i = headerLine + 1; headerLine >= 0 && i < to; i++) {
            if (!consumed[i]) {
                for (TextWord word : lines.get(i).text().words()) {
                    tokens.add(new Token(word, lines.get(i)));
                }
            }
        }
        return tokens;
    }

    /** The first unconsumed line in the range that holds every header cell; -1 when there is none. */
    private static int headerLine(List<NumberedLine> lines, boolean[] consumed, int from, int to,
            List<String> header) {
        for (int i = from; i < to; i++) {
            String key = DocumentLines.key(lines.get(i).text());
            if (!consumed[i] && header.stream().allMatch(key::contains)) {
                return i;
            }
        }
        return -1;
    }

    private static List<CashAccount> cashAccounts(List<Token> tokens, String sha) {
        List<CashAccount> result = new ArrayList<>();
        for (List<Token> row : rows(tokens, t -> t.word().x() < CASH_ROW_START_MAX_X
                && CASH_ROW_START.matcher(t.text()).matches())) {
            NumberedLine line = row.getFirst().line();
            List<Money> amounts = pairs(row, firstPesos(row));
            requireAmounts(amounts, CASH_AMOUNTS, line);
            result.add(new CashAccount(accountCode(row.getFirst().text()), amounts.get(0), amounts.get(1), amounts.get(2),
                    amounts.get(3), row.getFirst().source(sha)));
        }
        return result;
    }

    /** The digits before the dash of a cash row start such as {@code 123-ABC}. */
    private static String accountCode(String rowStart) {
        return rowStart.substring(0, rowStart.indexOf('-'));
    }

    private static List<PortfolioPosition> equities(List<Token> tokens, String sha) {
        List<PortfolioPosition> result = new ArrayList<>();
        for (List<Token> row : rows(tokens, t -> t.word().x() < EQUITY_ROW_START_MAX_X && !t.text().equals(PESOS))) {
            result.add(equityPosition(row, sha));
        }
        return result;
    }

    /** One equity row: the ticker, the acquisition date, the quantity, then "$ price" and "$ value" pairs. */
    private static PortfolioPosition equityPosition(List<Token> row, String sha) {
        NumberedLine line = row.getFirst().line();
        int date = dateIndex(row);
        if (date < 0 || date + 1 >= row.size()) {
            throw new StatementParseException("unrecognizedLine", line.page(), line.number());
        }
        LocalDate acquired = parseRowDate(row.get(date).text(), line);
        String quantityText = row.get(date + 1).text();
        if (!QUANTITY.matcher(quantityText).matches()) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        BigDecimal quantity = new BigDecimal(quantityText.replace(".", "").replace(',', '.'));
        List<Money> amounts = pairs(row, firstPesos(row));
        requireAmounts(amounts, EQUITY_AMOUNTS, line);
        return new PortfolioPosition(PositionKind.EQUITY, row.getFirst().text(), Optional.of(quantity),
                Optional.of(amounts.get(1)), Optional.of(acquired), amounts.get(2), row.getFirst().source(sha));
    }

    /** Index of the first date cell after the ticker; -1 when the row has none. */
    private static int dateIndex(List<Token> row) {
        for (int i = 1; i < row.size(); i++) {
            if (ROW_DATE.matcher(row.get(i).text()).matches()) {
                return i;
            }
        }
        return -1;
    }

    private static LocalDate parseRowDate(String text, NumberedLine line) {
        try {
            return LocalDate.parse(text, ROW_FORMAT);
        } catch (DateTimeParseException _) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static void requireAmounts(List<Money> amounts, int expected, NumberedLine line) {
        if (amounts.size() < expected) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        if (amounts.size() > expected) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
    }

    /** Fund rows: the name words, then the trust number, then "$" and the balance, read as one stream. */
    private static List<FundRow> funds(List<Token> tokens, String sha) {
        List<FundRow> result = new ArrayList<>();
        List<String> name = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            Token token = tokens.get(i);
            if (TRUST_NUMBER.matcher(token.text()).matches()) {
                result.add(fundRow(tokens, i, name, sha));
                name.clear();
                i += 3;
            } else {
                if (token.word().x() >= FUND_NAME_MIN_X && !token.text().equals(PESOS)) {
                    name.add(token.text());
                }
                i++;
            }
        }
        if (!name.isEmpty()) {
            Token last = tokens.getLast();
            throw new StatementParseException("unrecognizedLine", last.line().page(), last.line().number());
        }
        return result;
    }

    /** The fund whose trust number is at {@code index}: the words gathered so far are its name, "$ balance" follows. */
    private static FundRow fundRow(List<Token> tokens, int index, List<String> name, String sha) {
        Token token = tokens.get(index);
        if (name.isEmpty()) {
            throw new StatementParseException("unrecognizedLine", token.line().page(), token.line().number());
        }
        if (index + 2 >= tokens.size() || !tokens.get(index + 1).text().equals(PESOS)) {
            throw new StatementParseException("missingAmount", token.line().page(), token.line().number());
        }
        return new FundRow(String.join(" ", name), token.text().replace("-", ""),
                money(tokens.get(index + 2).text(), tokens.get(index + 2).line()), token.source(sha));
    }

    /** Splits the stream into rows, each starting at a token that satisfies {@code start}; earlier tokens drop. */
    private static List<List<Token>> rows(List<Token> tokens, Predicate<Token> start) {
        List<List<Token>> rows = new ArrayList<>();
        for (Token token : tokens) {
            if (start.test(token)) {
                rows.add(new ArrayList<>());
            }
            if (!rows.isEmpty()) {
                rows.getLast().add(token);
            }
        }
        return rows;
    }

    private static int firstPesos(List<Token> row) {
        for (int i = 0; i < row.size(); i++) {
            if (row.get(i).text().equals(PESOS)) {
                return i;
            }
        }
        return row.size();
    }

    /** The amounts of every "$ number" pair from {@code from} on; a "$" without number is an error. */
    private static List<Money> pairs(List<Token> row, int from) {
        List<Money> amounts = new ArrayList<>();
        for (int i = from; i < row.size(); i++) {
            if (row.get(i).text().equals(PESOS)) {
                amounts.add(amountAfter(row, i));
            }
        }
        return amounts;
    }

    private static Money amountAfter(List<Token> row, int pesos) {
        if (pesos + 1 >= row.size()) {
            throw new StatementParseException("missingAmount", row.get(pesos).line().page(),
                    row.get(pesos).line().number());
        }
        return money(row.get(pesos + 1).text(), row.get(pesos + 1).line());
    }

    // ---------------------------------------------------------------- reconciliation

    private static void reconcile(Map<PortfolioFigure, SourcedMoney> figures, Detail detail,
            List<FundStatement> funds) {
        Money assets = Money.zero(COP);
        for (PortfolioFigure figure : List.of(PortfolioFigure.CASH, PortfolioFigure.EQUITY,
                PortfolioFigure.FIXED_INCOME, PortfolioFigure.ACTIVE_REPOS, PortfolioFigure.ACTIVE_SIMULTANEOUS,
                PortfolioFigure.COLLECTIVE_FUNDS, PortfolioFigure.EQUITY_COLLATERAL,
                PortfolioFigure.FIXED_INCOME_COLLATERAL)) {
            assets = assets.plus(figures.get(figure).money());
        }
        expect(Check.ASSETS_TOTAL, figures.get(PortfolioFigure.TOTAL_ASSETS), assets);
        expect(Check.LIABILITIES_TOTAL, figures.get(PortfolioFigure.TOTAL_LIABILITIES),
                figures.get(PortfolioFigure.PASSIVE_REPOS).money()
                        .plus(figures.get(PortfolioFigure.PASSIVE_SIMULTANEOUS).money()));
        expect(Check.PORTFOLIO_TOTAL, figures.get(PortfolioFigure.TOTAL_PORTFOLIO),
                figures.get(PortfolioFigure.TOTAL_ASSETS).money()
                        .minus(figures.get(PortfolioFigure.TOTAL_LIABILITIES).money()));

        Money equities = Money.zero(COP);
        for (PortfolioPosition position : detail.equities()) {
            equities = equities.plus(position.value());
        }
        Money fundTotal = Money.zero(COP);
        for (FundRow fund : detail.funds()) {
            fundTotal = fundTotal.plus(fund.balance());
        }
        expect(Check.POSITIONS_TOTAL, figures.get(PortfolioFigure.CASH), detail.cash().total());
        expect(Check.POSITIONS_TOTAL, figures.get(PortfolioFigure.EQUITY), equities);
        expect(Check.POSITIONS_TOTAL, figures.get(PortfolioFigure.COLLECTIVE_FUNDS), fundTotal);
        for (Map.Entry<Section, SourcedMoney> total : detail.totals().entrySet()) {
            expect(Check.POSITIONS_TOTAL, figures.get(total.getKey().figure), total.getValue().money());
        }

        CashAccount cash = detail.cash();
        Money parts = cash.available().plus(cash.clearing()).plus(cash.blocked());
        expect(Check.POSITION_VALUE, new SourcedMoney(cash.total(), cash.source()), parts);
        for (PortfolioPosition position : detail.equities()) {
            BigDecimal value = position.quantity().orElseThrow()
                    .multiply(position.unitPrice().orElseThrow().amount());
            expect(Check.POSITION_VALUE, new SourcedMoney(position.value(), position.source()),
                    new Money(value, COP));
        }

        for (FundRow row : detail.funds()) {
            String hash = Account.identify(INSTITUTION, AccountKind.INVESTMENT_FUND, row.trust()).numberHash();
            Optional<FundStatement> page = funds.stream()
                    .filter(f -> f.account().numberHash().equals(hash)).findFirst();
            Money closing = page.map(f -> f.closingBalance().money()).orElse(Money.zero(COP));
            if (page.isEmpty() || closing.amount().compareTo(row.balance().amount()) != 0) {
                throw new StatementReconciliationException(Check.FUND_CROSS_CHECK, row.source(), row.balance(),
                        closing);
            }
        }
    }

    /** "Expected" is the figure the document prints; "actual" is what the other figures or parts imply. */
    private static void expect(Check check, SourcedMoney printed, Money computed) {
        if (printed.money().amount().compareTo(computed.amount()) != 0) {
            throw new StatementReconciliationException(check, printed.source(), printed.money(), computed);
        }
    }

    // ---------------------------------------------------------------- helpers

    /** A Colombian-format amount with two decimals (dot thousands, comma decimals). */
    private static Money money(String text, NumberedLine line) {
        if (!MONEY.matcher(text).matches()) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        return new Money(new BigDecimal(text.replace(".", "").replace(',', '.')), COP);
    }

    private static int indexOfPesos(List<TextWord> words) {
        for (int i = 0; i < words.size(); i++) {
            if (words.get(i).text().equals(PESOS)) {
                return i;
            }
        }
        return -1;
    }

    private static int titleLine(List<NumberedLine> lines) {
        for (int i = 0; i < lines.size(); i++) {
            if (DocumentLines.key(lines.get(i).text()).contains(KEY_TITLE)) {
                return i;
            }
        }
        return -1;
    }

    private static List<String> keys(String... labels) {
        return Arrays.stream(labels).map(TextNormalizer::key).toList();
    }
}
