package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.COP;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.DAY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.FIELD_KEY;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_FIRST_SUMMARY_LABEL;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.KEY_TOTAL_DEBT;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.MINUS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.PLUS;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.REQUIRED_FIGURES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.SUMMARY_LINES;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardParserConstants.SUMMARY_RIGHT_BLOCK_X;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.model.SourcedMoney;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.CardFigure;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Parsed;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.Sign;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.model.SummaryLine;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.nu.utils.constants.NuCardRowsConstants;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * Reads the right-hand block of the summary page of a Nu credit card statement, line by line: it starts at the first
 * summary label and ends with the total debt line. Every line is a label, an optional sign word and an amount.
 */
public final class NuCardSummaryReader {

    private final int page;
    private final StatementPeriod period;
    private final String sha;
    private final Map<CardFigure, SourcedMoney> figures = new EnumMap<>(CardFigure.class);
    private boolean inBox;
    private boolean ended;

    public NuCardSummaryReader(int page, StatementPeriod period, String sha) {
        this.page = page;
        this.period = period;
        this.sha = sha;
    }

    /** Reads the next line of the document; lines of other pages, the footer and the lines after the box are skipped. */
    public void accept(NumberedLine line) {
        if (ended || line.page() != page || line.text().y() > NuCardRowsConstants.FOOTER_Y) {
            return;
        }
        List<TextWord> right = line.text().words().stream().filter(word -> word.x() >= SUMMARY_RIGHT_BLOCK_X).toList();
        if (right.isEmpty()) {
            return;
        }
        inBox = inBox || startsBox(right);
        if (inBox) {
            readFigureLine(line, right);
        }
    }

    /** The figures read, once the whole document has been fed. */
    public Map<CardFigure, SourcedMoney> finish() {
        if (!inBox) {
            throw new StatementParseException("summaryNotFound", page, 0);
        }
        for (CardFigure required : REQUIRED_FIGURES) {
            if (!figures.containsKey(required)) {
                throw new StatementParseException("summaryFieldMissing", page, 0, Map.of(FIELD_KEY, required.name()));
            }
        }
        return figures;
    }

    private static boolean startsBox(List<TextWord> right) {
        return right.size() >= 2 && labelKey(right, hasSign(right)).equals(KEY_FIRST_SUMMARY_LABEL);
    }

    private void readFigureLine(NumberedLine line, List<TextWord> right) {
        if (right.size() < 2 || !NuAmounts.matches(right.getLast().text())) {
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
        }
        boolean signed = hasSign(right);
        Sign sign = signOf(right, signed);
        Parsed amount = NuAmounts.parse(right.getLast().text());
        if (amount.sign() != Sign.NONE) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        SummaryLine target = targetOf(labelKey(right, signed), right, signed, line);
        if (figures.containsKey(target.figure())) {
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
        }
        if (sign != target.sign() && !(amount.isZero() && sign == Sign.NONE)) {
            throw new StatementParseException("unexpectedSign", line.page(), line.number());
        }
        Money money = new Money(sign == Sign.MINUS ? amount.magnitude().negate() : amount.magnitude(), COP);
        figures.put(target.figure(),
                new SourcedMoney(money, new SourceRef(sha, line.page(), line.number())));
    }

    /** The figure a label feeds and the sign it must print; the total debt line also ends the box. */
    private SummaryLine targetOf(String label, List<TextWord> right, boolean signed, NumberedLine line) {
        if (label.startsWith(KEY_TOTAL_DEBT)) {
            checkTotalDebtDate(right, signed, line);
            ended = true;
            return new SummaryLine(CardFigure.TOTAL_DEBT, Sign.NONE);
        }
        SummaryLine known = SUMMARY_LINES.get(label);
        if (known == null) {
            throw new StatementParseException("unrecognizedSummaryLine", line.page(), line.number());
        }
        return known;
    }

    /** The sign is a word of its own right before the amount. */
    private static boolean hasSign(List<TextWord> right) {
        if (right.size() < 3) {
            return false;
        }
        String before = right.get(right.size() - 2).text();
        return before.equals(PLUS) || before.equals(MINUS);
    }

    private static Sign signOf(List<TextWord> right, boolean signed) {
        if (!signed) {
            return Sign.NONE;
        }
        return right.get(right.size() - 2).text().equals(PLUS) ? Sign.PLUS : Sign.MINUS;
    }

    private static String labelKey(List<TextWord> right, boolean signed) {
        int end = right.size() - (signed ? 2 : 1);
        return TextNormalizer.key(right.subList(0, end).stream().map(TextWord::text).toList());
    }

    /** The total debt line names the cut date as a day and a full month name: it must be the end of the period. */
    private void checkTotalDebtDate(List<TextWord> right, boolean signed, NumberedLine line) {
        int end = right.size() - (signed ? 2 : 1);
        if (end < 2) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        String day = right.get(end - 2).text();
        OptionalInt month = NuMonths.parseFullName(right.get(end - 1).text());
        if (month.isEmpty() || !DAY.matcher(day).matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        if (Integer.parseInt(day) != period.to().getDayOfMonth() || month.getAsInt() != period.to().getMonthValue()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }
}
