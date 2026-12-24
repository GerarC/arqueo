package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import io.github.gerarc.arqueo.domain.statement.model.Term;
import io.github.gerarc.arqueo.domain.statement.model.TermKind;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.regex.Matcher;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardRowsConstants;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardExtrasConstants.*;

/** What the card statements print besides the movements: instalments, pending balance, rates and due date. */
public final class BancolombiaCardExtras {

    private BancolombiaCardExtras() {
    }

    /** The detail of a row of the newer layout; the pending balance is the amount of the last column. */
    public static Optional<LineDetail> newer(List<TextWord> cells, NumberedLine line, Currency currency) {
        Optional<Money> pending = BancolombiaCardAmounts.cells(cells, line).stream()
                .filter(cell -> cell.x() >= NEWER_PENDING_MIN_X)
                .findFirst().map(cell -> new Money(cell.value(), currency));
        return detail(cells, pending, NEWER_MONTHLY_MIN_X, NEWER_ANNUAL_MIN_X, NEWER_RATES_MAX_X);
    }

    /** The detail of a row of the older layout, whose amounts carry no symbol. */
    public static Optional<LineDetail> legacy(List<TextWord> cells, Currency currency) {
        Optional<Money> pending = cells.stream()
                .filter(word -> word.x() >= LEGACY_PENDING_MIN_X && word.x() < LEGACY_PENDING_MAX_X)
                .filter(word -> BancolombiaLegacyCardRows.isAmount(word.text()))
                .findFirst()
                .map(word -> new Money(BancolombiaLegacyCardSections.parse(word.text()), currency));
        return detail(cells, pending, LEGACY_MONTHLY_MIN_X, LEGACY_ANNUAL_MIN_X, LEGACY_RATES_MAX_X);
    }

    private static Optional<LineDetail> detail(List<TextWord> cells, Optional<Money> pending, double monthlyX,
            double annualX, double ratesEndX) {
        Optional<String[]> plan = cells.stream().map(TextWord::text)
                .filter(BancolombiaCardAmounts::isInstallment).findFirst().map(text -> text.split("/"));
        LineDetail detail = new LineDetail(plan.map(parts -> Integer.valueOf(parts[0])),
                plan.map(parts -> Integer.valueOf(parts[1])), pending,
                rate(cells, monthlyX, annualX), rate(cells, annualX, ratesEndX));
        return detail.isEmpty() ? Optional.empty() : Optional.of(detail);
    }

    private static Optional<BigDecimal> rate(List<TextWord> cells, double from, double to) {
        return cells.stream().filter(word -> word.x() >= from && word.x() < to)
                .map(word -> word.text().replace("%", ""))
                .filter(text -> RATE_VALUE.matcher(text).matches())
                .findFirst().map(text -> new BigDecimal(text.replace(',', '.')));
    }

    /**
     * The newer layout writes the date as "mon. dd, yyyy" under the "Pagar antes de" label; a statement with nothing
     * to pay prints a dash, and then there is no date.
     */
    public static Optional<Term> newerDueDate(List<NumberedLine> lines, String sha) {
        for (NumberedLine label : lines) {
            Optional<TextWord> start = label.text().words().stream()
                    .filter(word -> word.text().equals(DUE_LABEL_FIRST_WORD)).findFirst();
            if (start.isEmpty() || !joined(label.text().words()).contains(DUE_LABEL)) {
                continue;
            }
            double x = start.get().x();
            for (NumberedLine line : lines) {
                double below = line.text().y() - label.text().y();
                if (line.page() != label.page() || below <= 0 || below > DUE_MAX_BELOW) {
                    continue;
                }
                List<TextWord> words = line.text().words().stream()
                        .filter(word -> word.x() >= x - DUE_LEFT && word.x() <= x + DUE_RIGHT).toList();
                if (words.size() == 3) {
                    Optional<LocalDate> date = date(words.get(0).text(), words.get(1).text(), words.get(2).text());
                    if (date.isPresent()) {
                        return Optional.of(term(date.get(), sha, line));
                    }
                }
            }
        }
        return Optional.empty();
    }

    /** The older layout prints the date after the two amounts of the payment coupon. */
    public static Optional<Term> legacyDueDate(List<NumberedLine> lines, String sha) {
        for (NumberedLine line : lines) {
            List<TextWord> words = line.text().words();
            if (words.size() == LEGACY_COUPON_WORDS && words.getFirst().text().equals("$")
                    && words.get(2).text().equals("$")) {
                // A statement with nothing to pay prints zeros instead of a date: then there is none.
                Optional<LocalDate> date = slashDate(words.getLast().text());
                if (date.isPresent()) {
                    return Optional.of(term(date.get(), sha, line));
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<LocalDate> slashDate(String text) {
        Matcher matcher = BancolombiaCardRowsConstants.DATE.matcher(text);
        if (!matcher.matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.of(Integer.parseInt(matcher.group(3)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(1))));
        } catch (DateTimeException _) {
            return Optional.empty();
        }
    }

    private static Term term(LocalDate date, String sha, NumberedLine line) {
        return new Term(TermKind.DUE_DATE, "", date.toString(), new SourceRef(sha, line.page(), line.number()));
    }

    private static String joined(List<TextWord> words) {
        return String.join(" ", words.stream().map(TextWord::text).toList());
    }

    private static Optional<LocalDate> date(String month, String day, String year) {
        OptionalInt number = BancolombiaCardAmounts.month(month);
        String dayDigits = day.replace(",", "");
        if (number.isEmpty() || !DIGITS.matcher(dayDigits).matches() || !DIGITS.matcher(year).matches()) {
            return Optional.empty();
        }
        try {
            return Optional.of(LocalDate.of(Integer.parseInt(year), number.getAsInt(), Integer.parseInt(dayDigits)));
        } catch (DateTimeException _) {
            return Optional.empty();
        }
    }
}
