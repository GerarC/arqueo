package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.extraction.utils.DocumentLines;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.exception.StatementParseException;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardRowsKind;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.BancolombiaCardRowsRow;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.model.Page;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardRowsConstants.*;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaCardAmountsConstants.INSTALLMENT_PATTERN;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils.constants.BancolombiaLegacyCardConstants.*;

/**
 * Reads the movements of the older credit card layout. A row is one physical line anchored by its {@code DD/MM/YYYY}
 * date (at most the authorization number comes before it); the description runs up to the first amount, which is the
 * movement value ("Valor Original"); what follows must be amounts, an installments cell or rates, and nothing else is
 * skipped. Lines without a date (the original-currency note under a dollar purchase, the page footer) are not rows:
 * a movement lost that way makes the section fail reconciliation.
 */
public final class BancolombiaLegacyCardRows {

    private BancolombiaLegacyCardRows() {
    }

    /** The rows of every page of a section, in document order. */
    public static List<BancolombiaCardRowsRow> read(List<Page> pages, StatementPeriod period, Currency currency,
                                                    String sha) {
        List<BancolombiaCardRowsRow> rows = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            boolean inTable = i > 0; // a continuation page may start straight with rows
            for (NumberedLine line : pages.get(i).lines()) {
                if (!inTable) {
                    inTable = DocumentLines.key(line.text()).contains(KEY_VALUE_COLUMN);
                    continue;
                }
                row(line, period, currency, sha).ifPresent(rows::add);
            }
            if (!inTable) {
                throw new StatementParseException("movementsHeaderNotFound", pages.get(i).number(), 0);
            }
        }
        return rows;
    }

    private static Optional<BancolombiaCardRowsRow> row(NumberedLine line, StatementPeriod period, Currency currency,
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
        LocalDate date = BancolombiaCardRows.date(words.get(dateIndex).text(), line);
        if (date.isAfter(period.to())) {
            throw new StatementParseException("dateOutsidePeriod", line.page(), line.number());
        }
        int amounts = dateIndex + 1;
        while (amounts < words.size() && !AMOUNT.matcher(words.get(amounts).text()).matches()) {
            amounts++;
        }
        List<TextWord> descriptionWords = words.subList(dateIndex + 1, amounts);
        if (descriptionWords.isEmpty()) {
            throw new StatementParseException("missingDescription", line.page(), line.number());
        }
        if (amounts == words.size()) {
            throw new StatementParseException("missingAmount", line.page(), line.number());
        }
        checkCells(words.subList(amounts, words.size()), line);

        String description = String.join(" ", descriptionWords.stream().map(TextWord::text).toList());
        Money printed;
        try {
            printed = new Money(BancolombiaLegacyCardSections.parse(words.get(amounts).text()), currency);
        } catch (IllegalArgumentException _) {
            throw new StatementParseException("invalidAmount", line.page(), line.number());
        }
        BancolombiaCardRowsKind kind = kind(TextNormalizer.key(description));
        BancolombiaCardRows.checkSign(kind, printed, line);
        return Optional.of(new BancolombiaCardRowsRow(kind, date, description, printed,
                new SourceRef(sha, line.page(), line.number()),
                BancolombiaCardExtras.legacy(words.subList(amounts, words.size()), currency)));
    }

    static boolean isAmount(String text) {
        return AMOUNT.matcher(text).matches();
    }

    /** The kind of the shared layout plus the cash advance and its commission, which this layout prints. */
    private static BancolombiaCardRowsKind kind(String descriptionKey) {
        if (descriptionKey.startsWith(KEY_ADVANCE_FEE)) {
            return BancolombiaCardRowsKind.FEE;
        }
        if (descriptionKey.startsWith(KEY_ADVANCE)) {
            return BancolombiaCardRowsKind.ADVANCE;
        }
        return BancolombiaCardRows.kind(descriptionKey);
    }

    /** Everything after the description must be an amount, one installments cell or a rate. */
    private static void checkCells(List<TextWord> cells, NumberedLine line) {
        boolean installments = false;
        for (TextWord cell : cells) {
            String text = cell.text();
            if (INSTALLMENT_PATTERN.matcher(text).matches()) {
                if (installments) {
                    throw new StatementParseException("unrecognizedLine", line.page(), line.number());
                }
                installments = true;
            } else if (!AMOUNT.matcher(text).matches() && !RATE.matcher(text).matches()) {
                throw new StatementParseException("unrecognizedLine", line.page(), line.number());
            }
        }
    }
}
