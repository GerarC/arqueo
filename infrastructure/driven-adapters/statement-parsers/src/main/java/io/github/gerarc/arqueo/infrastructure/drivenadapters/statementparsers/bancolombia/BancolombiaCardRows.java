package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaCardAmounts.Cell;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.BancolombiaCardSections.Page;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the movements pages of one currency section of a Bancolombia credit card statement. A row is one physical
 * line anchored by its {@code DD/MM/YYYY} date (the authorization number before it has several shapes and is never
 * read); the description runs up to the first amount; the first amount is the movement value, the installments cell,
 * the instalment and balance amounts and the interest rates after it are only checked for shape (ADR 0024).
 * Lines that are not anchored by a date are headings and boilerplate and are skipped: a movement lost that way would
 * make the section fail reconciliation.
 */
final class BancolombiaCardRows {

    /** What kind of movement a row is. */
    enum Kind {
        PURCHASE, PAYMENT, FEE, INTEREST, CREDIT_BALANCE_MOVED_OUT, CREDIT_BALANCE_MOVED_IN, CREDIT_BALANCE_REFUND
    }

    /**
     * One movement, with the value as the document prints it (a purchase positive, a payment negative).
     *
     * @param printed the value of the movement column
     * @param source  the line of the row
     */
    record Row(Kind kind, LocalDate date, String description, Money printed, SourceRef source) {

        /** True for the rows that move a credit balance between the ledgers of the card or give it back. */
        boolean movesCreditBalance() {
            return kind == Kind.CREDIT_BALANCE_MOVED_OUT || kind == Kind.CREDIT_BALANCE_MOVED_IN
                    || kind == Kind.CREDIT_BALANCE_REFUND;
        }
    }

    // Literals printed in the Bancolombia credit card statement (start of the description of each kind of row);
    // matched ignoring accents, case and spaces.
    private static final String PAYMENT_DESCRIPTION = "ABONO";
    private static final String FEE_DESCRIPTION = "CUOTA DE MANEJO";
    private static final String INTEREST_DESCRIPTION = "INTERESES CORRIENTES";
    // The document cuts these descriptions short ("... SALDO A FAVO"), so only their first two words are matched.
    private static final String MOVED_OUT_DESCRIPTION = "TRASLADO SALDO";
    private static final String MOVED_IN_DESCRIPTION = "APLICACION SALDO";
    private static final String REFUND_DESCRIPTION = "DEVOLUCION SALDO";

    private static final String KEY_PAYMENT = TextNormalizer.key(PAYMENT_DESCRIPTION);
    private static final String KEY_FEE = TextNormalizer.key(FEE_DESCRIPTION);
    private static final String KEY_INTEREST = TextNormalizer.key(INTEREST_DESCRIPTION);
    private static final String KEY_MOVED_OUT = TextNormalizer.key(MOVED_OUT_DESCRIPTION);
    private static final String KEY_MOVED_IN = TextNormalizer.key(MOVED_IN_DESCRIPTION);
    private static final String KEY_REFUND = TextNormalizer.key(REFUND_DESCRIPTION);

    private static final Pattern DATE = Pattern.compile("(\\d{2})/(\\d{2})/(\\d{4})");
    /** An interest rate cell, with or without its percent sign (or the sign alone). */
    private static final Pattern RATE = Pattern.compile("\\d[\\d.,]*%?|%");

    /** The date word starts about here; the position varies a little between files, so the range is generous. */
    private static final double DATE_MIN_X = 60.0;
    private static final double DATE_MAX_X = 130.0;
    /** At most the authorization number comes before the date. */
    private static final int MAX_WORDS_BEFORE_DATE = 1;

    private BancolombiaCardRows() {
    }

    /** The rows of every movements page of a section, in document order. */
    static List<Row> read(List<Page> pages, StatementPeriod period, Currency currency, String sha) {
        List<Row> rows = new ArrayList<>();
        for (Page page : pages) {
            boolean inTable = false;
            for (NumberedLine line : page.lines()) {
                if (!inTable) {
                    inTable = BancolombiaCardSections.isDetailsTitle(DocumentLines.key(line.text()));
                    continue;
                }
                row(line, period, currency, sha).ifPresent(rows::add);
            }
            if (!inTable) {
                throw new StatementParseException("movementsHeaderNotFound", page.number(), 0);
            }
        }
        return rows;
    }

    private static Optional<Row> row(NumberedLine line, StatementPeriod period, Currency currency,
            String sha) {
        List<TextWord> words = line.text().words();
        int dateIndex = -1;
        for (int i = 0; i <= MAX_WORDS_BEFORE_DATE && i < words.size(); i++) {
            TextWord word = words.get(i);
            if (DATE.matcher(word.text()).matches() && word.x() >= DATE_MIN_X && word.x() <= DATE_MAX_X) {
                dateIndex = i;
                break;
            }
        }
        if (dateIndex < 0) {
            return Optional.empty();
        }
        LocalDate date = date(words.get(dateIndex).text(), line);
        // A movement may be dated before the billed period (it is posted late, so it is billed in the next cut), never
        // after its end.
        if (date.isAfter(period.to())) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }

        int amounts = dateIndex + 1;
        while (amounts < words.size() && !BancolombiaCardAmounts.startsCell(words.get(amounts).text())) {
            amounts++;
        }
        List<TextWord> descriptionWords = words.subList(dateIndex + 1, amounts);
        if (descriptionWords.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        String description = String.join(" ", descriptionWords.stream().map(TextWord::text).toList());

        List<TextWord> cells = words.subList(amounts, words.size());
        List<Cell> amountCells = BancolombiaCardAmounts.cells(cells, line);
        if (amountCells.isEmpty()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        checkCells(cells, line);

        Money printed;
        try {
            printed = new Money(amountCells.get(0).value(), currency);
        } catch (IllegalArgumentException e) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        Kind kind = kind(TextNormalizer.key(description));
        checkSign(kind, printed, line);
        return Optional.of(new Row(kind, date, description, printed,
                new SourceRef(sha, line.page(), line.number())));
    }

    private static LocalDate date(String text, NumberedLine line) {
        Matcher matcher = DATE.matcher(text);
        if (!matcher.matches()) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
        try {
            return LocalDate.of(Integer.parseInt(matcher.group(3)), Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(1)));
        } catch (DateTimeException e) {
            throw new StatementParseException("invalidDate", line.page(), line.number());
        }
    }

    private static Kind kind(String descriptionKey) {
        if (descriptionKey.startsWith(KEY_PAYMENT)) {
            return Kind.PAYMENT;
        }
        if (descriptionKey.startsWith(KEY_FEE)) {
            return Kind.FEE;
        }
        if (descriptionKey.startsWith(KEY_INTEREST)) {
            return Kind.INTEREST;
        }
        if (descriptionKey.startsWith(KEY_MOVED_OUT)) {
            return Kind.CREDIT_BALANCE_MOVED_OUT;
        }
        if (descriptionKey.startsWith(KEY_MOVED_IN)) {
            return Kind.CREDIT_BALANCE_MOVED_IN;
        }
        if (descriptionKey.startsWith(KEY_REFUND)) {
            return Kind.CREDIT_BALANCE_REFUND;
        }
        return Kind.PURCHASE;
    }

    /** Everything after the first amount must be an amount, one installments cell or a rate; nothing else is skipped. */
    private static void checkCells(List<TextWord> cells, NumberedLine line) {
        boolean installments = false;
        int i = 0;
        while (i < cells.size()) {
            String text = cells.get(i).text();
            if (text.equals("$")) {
                i += 2; // the amount word was validated by Amounts.cells
            } else if (BancolombiaCardAmounts.startsCell(text)) {
                i++;
            } else if (BancolombiaCardAmounts.isInstallment(text)) {
                if (installments) {
                    throw new StatementParseException("unrecognizedLine", line.page(), line.number());
                }
                installments = true;
                checkInstallments(text, line);
                i++;
            } else if (RATE.matcher(text).matches()) {
                i++;
            } else {
                throw new StatementParseException("unrecognizedLine", line.page(), line.number());
            }
        }
    }

    /**
     * {@code n/m}: a purchase is recorded once, at its full printed value, on its purchase date, so only the first
     * installment (or the last one, when it is paid in full) can be read. A later installment of a plan would be the
     * balance carried from an earlier statement, and no sample of it exists yet.
     */
    private static void checkInstallments(String text, NumberedLine line) {
        String[] parts = text.split("/");
        int number = Integer.parseInt(parts[0]);
        int total = Integer.parseInt(parts[1]);
        if (number != total && number != 1) {
            throw new StatementParseException("unsupportedInstallment", line.page(), line.number());
        }
    }

    /** The sign must be the one the kind implies; a refund of a credit balance is taken as printed. */
    private static void checkSign(Kind kind, Money printed, NumberedLine line) {
        boolean ok = switch (kind) {
            case PURCHASE, FEE, INTEREST, CREDIT_BALANCE_MOVED_OUT -> printed.signum() > 0;
            case PAYMENT, CREDIT_BALANCE_MOVED_IN -> printed.signum() < 0;
            case CREDIT_BALANCE_REFUND -> printed.signum() != 0;
        };
        if (!ok) {
            throw new StatementParseException("unexpectedSign", line.page(), line.number());
        }
    }
}
