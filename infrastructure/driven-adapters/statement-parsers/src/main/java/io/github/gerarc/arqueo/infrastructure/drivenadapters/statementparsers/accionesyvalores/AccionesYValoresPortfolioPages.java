package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.accionesyvalores;

import io.github.gerarc.arqueo.domain.account.model.Account;
import io.github.gerarc.arqueo.domain.account.model.AccountKind;
import io.github.gerarc.arqueo.domain.account.model.Institution;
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
import io.github.gerarc.arqueo.domain.statement.exception.StatementReconciliationException.Check;
import io.github.gerarc.arqueo.domain.statement.model.FundStatement;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioFigure;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioPosition;
import io.github.gerarc.arqueo.domain.statement.model.PortfolioSnapshot;
import io.github.gerarc.arqueo.domain.statement.model.PositionKind;
import io.github.gerarc.arqueo.domain.statement.model.ReconciliationStatus;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Currency;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
final class AccionesYValoresPortfolioPages {

    private static final Currency COP = AccionesYValoresFundPage.COP;
    private static final Institution INSTITUTION = new Institution("accionesyvalores");

    // Literals printed in the unified statement; matched ignoring accents, case and spaces.
    private static final String KEY_TITLE = TextNormalizer.key("Extracto de Inversiones");
    private static final String KEY_TOTAL = TextNormalizer.key("Total Portafolio");
    private static final String KEY_AVAILABLE_CASH = TextNormalizer.key("Saldo Disponible");
    private static final String KEY_TRUST = TextNormalizer.key("Fideicomiso");
    private static final String KEY_DE = TextNormalizer.key("de");

    private static final Map<String, PortfolioFigure> FIGURE_LABELS = Map.ofEntries(
            Map.entry(TextNormalizer.key("Saldos en Efectivo"), PortfolioFigure.CASH),
            Map.entry(TextNormalizer.key("Renta Variable"), PortfolioFigure.EQUITY),
            Map.entry(TextNormalizer.key("Renta Fija"), PortfolioFigure.FIXED_INCOME),
            Map.entry(TextNormalizer.key("Repos Activos"), PortfolioFigure.ACTIVE_REPOS),
            Map.entry(TextNormalizer.key("Simultáneas Activas"), PortfolioFigure.ACTIVE_SIMULTANEOUS),
            Map.entry(TextNormalizer.key("Fondo de Inversión Colectiva"), PortfolioFigure.COLLECTIVE_FUNDS),
            Map.entry(TextNormalizer.key("Renta Variable - Repo y otras garantías"),
                    PortfolioFigure.EQUITY_COLLATERAL),
            Map.entry(TextNormalizer.key("Renta Fija - Simultáneas y otras garantías"),
                    PortfolioFigure.FIXED_INCOME_COLLATERAL),
            Map.entry(TextNormalizer.key("Total Activos"), PortfolioFigure.TOTAL_ASSETS),
            Map.entry(TextNormalizer.key("Repos Pasivos"), PortfolioFigure.PASSIVE_REPOS),
            Map.entry(TextNormalizer.key("Simultáneas Pasivas"), PortfolioFigure.PASSIVE_SIMULTANEOUS),
            Map.entry(TextNormalizer.key("Total Pasivos"), PortfolioFigure.TOTAL_LIABILITIES),
            Map.entry(TextNormalizer.key("Total Portafolio"), PortfolioFigure.TOTAL_PORTFOLIO));

    /** Figures with no sample holding a value: a non-zero one is refused rather than guessed. */
    private static final List<PortfolioFigure> UNSUPPORTED_WHEN_NOT_ZERO = List.of(PortfolioFigure.FIXED_INCOME,
            PortfolioFigure.ACTIVE_REPOS, PortfolioFigure.ACTIVE_SIMULTANEOUS, PortfolioFigure.EQUITY_COLLATERAL,
            PortfolioFigure.FIXED_INCOME_COLLATERAL, PortfolioFigure.PASSIVE_REPOS,
            PortfolioFigure.PASSIVE_SIMULTANEOUS);

    /** The section labels of the detail page and the summary figure whose total each one repeats. */
    private enum Section {
        ASSETS("Activos", PortfolioFigure.TOTAL_ASSETS),
        CASH("Saldos en Efectivo", PortfolioFigure.CASH),
        EQUITY("Renta Variable", PortfolioFigure.EQUITY),
        FUNDS("Fondo de Inversión Colectiva", PortfolioFigure.COLLECTIVE_FUNDS),
        LIABILITIES("Pasivos", PortfolioFigure.TOTAL_LIABILITIES);

        private final String key;
        private final PortfolioFigure figure;

        Section(String label, PortfolioFigure figure) {
            this.key = TextNormalizer.key(label);
            this.figure = figure;
        }
    }

    // Header cells of the detail tables.
    private static final List<String> CASH_HEADER = keys("Cuenta", "Saldo", "Disponible", "Canje", "Bloqueado");
    private static final List<String> EQUITY_HEADER = keys("Nemotecnico", "Cantidad", "Precio", "Valoración");
    private static final List<String> FUND_HEADER = keys("Fideicomiso", "Saldo");

    private static final String PESOS = "$";
    private static final int VALUE_LINE_REACH = 3;
    private static final double SUMMARY_AMOUNT_MIN_X = 480.0;
    private static final double SECTION_AMOUNT_MIN_X = 700.0;
    private static final double SECTION_LABEL_MAX_X = 120.0;
    private static final double SECTION_LABEL_REGION_X = 400.0;
    // The first cell of a table row is centred in its column, so where its first word starts depends on the length of
    // the text: the row-start limits only have to stay left of the next column (dates start near 194, the cash
    // account cell is the widest and ends near 370).
    private static final double CASH_ROW_START_MAX_X = 300.0;
    private static final double EQUITY_ROW_START_MAX_X = 190.0;
    private static final double FUND_NAME_MIN_X = 190.0;
    private static final int CASH_AMOUNTS = 4;
    private static final int EQUITY_AMOUNTS = 3;
    private static final String LAST4_MASK = "****";
    private static final int LAST4 = 4;

    private static final Pattern MONEY = Pattern.compile("\\d{1,3}(\\.\\d{3})*,\\d{2}|\\d+,\\d{2}");
    private static final Pattern QUANTITY = Pattern.compile("\\d{1,3}(\\.\\d{3})*(,\\d+)?|\\d+(,\\d+)?");
    private static final Pattern CASH_ROW_START = Pattern.compile("(\\d+)-.*");
    private static final Pattern TRUST_NUMBER = Pattern.compile("\\d+-\\d+");
    private static final Pattern DAY = Pattern.compile("\\d{1,2}");
    private static final Pattern YEAR = Pattern.compile("\\d{4}");
    private static final Pattern ROW_DATE = Pattern.compile("\\d{1,2}/\\d{2}/\\d{4}");
    private static final DateTimeFormatter ROW_FORMAT = DateTimeFormatter.ofPattern("d/MM/uuuu");

    // Spanish month names printed in the date under the title.
    private static final Map<String, Integer> MONTHS = Map.ofEntries(
            Map.entry("ENERO", 1), Map.entry("FEBRERO", 2), Map.entry("MARZO", 3), Map.entry("ABRIL", 4),
            Map.entry("MAYO", 5), Map.entry("JUNIO", 6), Map.entry("JULIO", 7), Map.entry("AGOSTO", 8),
            Map.entry("SEPTIEMBRE", 9), Map.entry("OCTUBRE", 10), Map.entry("NOVIEMBRE", 11),
            Map.entry("DICIEMBRE", 12));

    /** One word with the line it was read from. */
    private record Token(TextWord word, NumberedLine line) {
        String text() {
            return word.text();
        }

        SourceRef source(String sha) {
            return new SourceRef(sha, line.page(), line.number());
        }
    }

    private record CashAccount(String code, Money available, Money clearing, Money blocked, Money total,
            SourceRef source) {
    }

    private record FundRow(String name, String trust, Money balance, SourceRef source) {
    }

    private record Detail(Map<Section, SourcedMoney> totals, CashAccount cash, List<PortfolioPosition> equities,
            List<FundRow> funds) {
    }

    private AccionesYValoresPortfolioPages() {
    }

    /**
     * Builds the reconciled snapshot.
     *
     * @param pages the pages of the document
     * @param sha   hash of the source file
     * @param funds the statements already read from the fund pages, for the cross check
     */
    static PortfolioSnapshot read(List<PageContent> pages, String sha, List<FundStatement> funds) {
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
            throw new StatementParseException("summaryNotFound", 0, 0);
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

    // ---------------------------------------------------------------- summary page

    private static LocalDate readSummary(List<NumberedLine> lines, String sha,
            Map<PortfolioFigure, SourcedMoney> figures) {
        int title = lineWith(lines, KEY_TITLE);
        LocalDate asOf = null;
        int dateLine = -1;
        for (int j = title + 1; j <= Math.min(lines.size() - 1, title + VALUE_LINE_REACH) && asOf == null; j++) {
            asOf = findDate(lines.get(j));
            dateLine = j;
        }
        if (asOf == null) {
            throw new StatementParseException("summaryNotFound", 0, 0);
        }
        boolean[] used = new boolean[lines.size()];
        for (int i = dateLine + 1; i < lines.size(); i++) {
            if (used[i]) {
                continue;
            }
            NumberedLine line = lines.get(i);
            List<TextWord> words = line.text().words();
            int marker = indexOfPesos(words);
            if (marker >= 0) {
                String label = TextNormalizer.key(words.subList(0, marker).stream().map(TextWord::text).toList());
                if (label.isEmpty()) {
                    continue;
                }
                PortfolioFigure figure = FIGURE_LABELS.get(label);
                if (figure == null) {
                    throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
                }
                put(figures, figure, summaryAmount(words, marker, line), line, sha);
            } else {
                PortfolioFigure figure = FIGURE_LABELS.get(TextNormalizer.key(words.stream()
                        .map(TextWord::text).toList()));
                if (figure == null) {
                    continue;
                }
                for (int j = i + 1; j <= Math.min(lines.size() - 1, i + VALUE_LINE_REACH); j++) {
                    List<TextWord> next = lines.get(j).text().words();
                    if (!used[j] && indexOfPesos(next) == 0 && next.get(0).x() >= SUMMARY_AMOUNT_MIN_X) {
                        used[j] = true;
                        put(figures, figure, summaryAmount(next, 0, lines.get(j)), lines.get(j), sha);
                        break;
                    }
                }
            }
        }
        for (PortfolioFigure figure : PortfolioFigure.values()) {
            if (!figures.containsKey(figure)) {
                throw new StatementParseException("summaryFieldMissing", 0, 0, Map.of("field", figure.name()));
            }
        }
        for (PortfolioFigure figure : UNSUPPORTED_WHEN_NOT_ZERO) {
            SourcedMoney value = figures.get(figure);
            if (value.money().signum() != 0) {
                throw new StatementParseException("unsupportedFigure", value.source().page(),
                        value.source().line(), Map.of("field", figure.name()));
            }
        }
        return asOf;
    }

    private static void put(Map<PortfolioFigure, SourcedMoney> figures, PortfolioFigure figure, Money amount,
            NumberedLine line, String sha) {
        if (figures.containsKey(figure)) {
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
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
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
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
                } catch (DateTimeException e) {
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
            List<TextWord> words = lines.get(i).text().words();
            if (words.get(0).x() >= SECTION_LABEL_MAX_X) {
                continue;
            }
            String key = TextNormalizer.key(words.stream().filter(w -> w.x() < SECTION_LABEL_REGION_X)
                    .map(TextWord::text).toList());
            for (Section section : Section.values()) {
                if (section.key.equals(key) && !at.containsKey(section)) {
                    at.put(section, i);
                    consumed[i] = true;
                    totals.put(section, sectionTotal(lines, i, consumed, sha));
                }
            }
        }
        for (Section section : Section.values()) {
            if (!at.containsKey(section)) {
                throw new StatementParseException("summaryFieldMissing", 0, 0,
                        Map.of("field", section.figure.name()));
            }
        }
        List<CashAccount> accounts = cashAccounts(sectionTokens(lines, at, consumed, Section.CASH, CASH_HEADER),
                sha);
        if (accounts.isEmpty()) {
            throw new StatementParseException("accountNumberNotFound", 0, 0);
        }
        if (accounts.size() > 1) {
            throw new StatementParseException("unsupportedFigure", accounts.get(1).source().page(),
                    accounts.get(1).source().line(), Map.of("field", "cashAccounts"));
        }
        List<PortfolioPosition> equities = equities(
                sectionTokens(lines, at, consumed, Section.EQUITY, EQUITY_HEADER), sha);
        List<FundRow> funds = funds(sectionTokens(lines, at, consumed, Section.FUNDS, FUND_HEADER), sha);
        return new Detail(totals, accounts.get(0), equities, funds);
    }

    /** The "$ amount" of a section line, on the same line or on one of the next few (at the far right). */
    private static SourcedMoney sectionTotal(List<NumberedLine> lines, int at, boolean[] consumed, String sha) {
        for (int j = at; j <= Math.min(lines.size() - 1, at + VALUE_LINE_REACH); j++) {
            if (j > at && consumed[j]) {
                break;
            }
            List<TextWord> words = lines.get(j).text().words();
            for (int k = 0; k + 1 < words.size(); k++) {
                if (words.get(k).text().equals(PESOS) && words.get(k).x() >= SECTION_AMOUNT_MIN_X) {
                    if (j > at) {
                        consumed[j] = true;
                    }
                    return new SourcedMoney(money(words.get(k + 1).text(), lines.get(j)),
                            new SourceRef(sha, lines.get(j).page(), lines.get(j).number()));
                }
            }
        }
        throw new StatementParseException("missingAmount", lines.get(at).page(), lines.get(at).number());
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
        int headerLine = -1;
        for (int i = from; i < to; i++) {
            String key = DocumentLines.key(lines.get(i).text());
            if (!consumed[i] && header.stream().allMatch(key::contains)) {
                headerLine = i;
                break;
            }
        }
        List<Token> tokens = new ArrayList<>();
        if (headerLine < 0) {
            return tokens;
        }
        for (int i = headerLine + 1; i < to; i++) {
            if (consumed[i]) {
                continue;
            }
            for (TextWord word : lines.get(i).text().words()) {
                tokens.add(new Token(word, lines.get(i)));
            }
        }
        return tokens;
    }

    private static List<CashAccount> cashAccounts(List<Token> tokens, String sha) {
        List<CashAccount> result = new ArrayList<>();
        for (List<Token> row : rows(tokens, t -> t.word().x() < CASH_ROW_START_MAX_X
                && CASH_ROW_START.matcher(t.text()).matches())) {
            Matcher start = CASH_ROW_START.matcher(row.get(0).text());
            start.matches();
            NumberedLine line = row.get(0).line();
            List<Money> amounts = pairs(row, firstPesos(row));
            if (amounts.size() < CASH_AMOUNTS) {
                throw new StatementParseException("missingAmount", line.page(), line.number());
            }
            if (amounts.size() > CASH_AMOUNTS) {
                throw new StatementParseException("invalidAmount", line.page(), line.number());
            }
            result.add(new CashAccount(start.group(1), amounts.get(0), amounts.get(1), amounts.get(2),
                    amounts.get(3), row.get(0).source(sha)));
        }
        return result;
    }

    private static List<PortfolioPosition> equities(List<Token> tokens, String sha) {
        List<PortfolioPosition> result = new ArrayList<>();
        for (List<Token> row : rows(tokens, t -> t.word().x() < EQUITY_ROW_START_MAX_X && !t.text().equals(PESOS))) {
            NumberedLine line = row.get(0).line();
            int date = -1;
            for (int i = 1; i < row.size() && date < 0; i++) {
                if (ROW_DATE.matcher(row.get(i).text()).matches()) {
                    date = i;
                }
            }
            if (date < 0 || date + 1 >= row.size()) {
                throw new StatementParseException("unrecognizedLine", line.page(), line.number());
            }
            LocalDate acquired;
            try {
                acquired = LocalDate.parse(row.get(date).text(), ROW_FORMAT);
            } catch (DateTimeParseException e) {
                throw new StatementParseException("invalidDate", line.page(), line.number());
            }
            String quantityText = row.get(date + 1).text();
            if (!QUANTITY.matcher(quantityText).matches()) {
                throw new StatementParseException("invalidAmount", line.page(), line.number());
            }
            BigDecimal quantity = new BigDecimal(quantityText.replace(".", "").replace(',', '.'));
            List<Money> amounts = pairs(row, firstPesos(row));
            if (amounts.size() < EQUITY_AMOUNTS) {
                throw new StatementParseException("missingAmount", line.page(), line.number());
            }
            if (amounts.size() > EQUITY_AMOUNTS) {
                throw new StatementParseException("invalidAmount", line.page(), line.number());
            }
            result.add(new PortfolioPosition(PositionKind.EQUITY, row.get(0).text(), Optional.of(quantity),
                    Optional.of(amounts.get(1)), Optional.of(acquired), amounts.get(2), row.get(0).source(sha)));
        }
        return result;
    }

    /** Fund rows: the name words, then the trust number, then "$" and the balance, read as one stream. */
    private static List<FundRow> funds(List<Token> tokens, String sha) {
        List<FundRow> result = new ArrayList<>();
        List<String> name = new ArrayList<>();
        int i = 0;
        while (i < tokens.size()) {
            Token token = tokens.get(i);
            if (TRUST_NUMBER.matcher(token.text()).matches()) {
                if (name.isEmpty()) {
                    throw new StatementParseException("unrecognizedLine", token.line().page(),
                            token.line().number());
                }
                if (i + 2 >= tokens.size() || !tokens.get(i + 1).text().equals(PESOS)) {
                    throw new StatementParseException("missingAmount", token.line().page(), token.line().number());
                }
                result.add(new FundRow(String.join(" ", name), token.text().replace("-", ""),
                        money(tokens.get(i + 2).text(), tokens.get(i + 2).line()), token.source(sha)));
                name.clear();
                i += 3;
                continue;
            }
            if (token.word().x() >= FUND_NAME_MIN_X && !token.text().equals(PESOS)) {
                name.add(token.text());
            }
            i++;
        }
        if (!name.isEmpty()) {
            Token last = tokens.get(tokens.size() - 1);
            throw new StatementParseException("unrecognizedLine", last.line().page(), last.line().number());
        }
        return result;
    }

    /** Splits the stream into rows, each starting at a token that satisfies {@code start}; earlier tokens drop. */
    private static List<List<Token>> rows(List<Token> tokens, Predicate<Token> start) {
        List<List<Token>> rows = new ArrayList<>();
        for (Token token : tokens) {
            if (start.test(token)) {
                rows.add(new ArrayList<>());
            }
            if (!rows.isEmpty()) {
                rows.get(rows.size() - 1).add(token);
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
            if (!row.get(i).text().equals(PESOS)) {
                continue;
            }
            if (i + 1 >= row.size()) {
                throw new StatementParseException("missingAmount", row.get(i).line().page(),
                        row.get(i).line().number());
            }
            amounts.add(money(row.get(i + 1).text(), row.get(i + 1).line()));
            i++;
        }
        return amounts;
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

    private static int lineWith(List<NumberedLine> lines, String key) {
        for (int i = 0; i < lines.size(); i++) {
            if (DocumentLines.key(lines.get(i).text()).contains(key)) {
                return i;
            }
        }
        return -1;
    }

    private static List<String> keys(String... labels) {
        return Arrays.stream(labels).map(TextNormalizer::key).toList();
    }
}
