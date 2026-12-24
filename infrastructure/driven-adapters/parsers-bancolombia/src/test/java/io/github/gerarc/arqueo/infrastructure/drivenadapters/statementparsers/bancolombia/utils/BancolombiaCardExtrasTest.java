package io.github.gerarc.arqueo.infrastructure.drivenadapters.statementparsers.bancolombia.utils;

import io.github.gerarc.arqueo.domain.extraction.model.NumberedLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextLine;
import io.github.gerarc.arqueo.domain.extraction.model.TextWord;
import io.github.gerarc.arqueo.domain.statement.model.LineDetail;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Currency;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Invented values placed in the columns the two card layouts use. */
class BancolombiaCardExtrasTest {

    private static final Currency COP = Currency.getInstance("COP");
    private static final String SHA = "a".repeat(64);

    @Test
    void readsInstalmentsPendingBalanceAndBothRatesOfTheNewerLayout() {
        NumberedLine row = line(100, "2/12", 332, "$", 372, "100,00", 378, "1,5000", 431, "%", 454,
                "19,5618", 470, "%", 497, "$", 534, "900,00", 539);

        LineDetail detail = BancolombiaCardExtras.newer(row.text().words(), row, COP).orElseThrow();

        assertThat(detail.installment()).contains(2);
        assertThat(detail.installments()).contains(12);
        assertThat(detail.pending().orElseThrow().amount()).isEqualByComparingTo("900.00");
        assertThat(detail.monthlyRate().orElseThrow()).isEqualByComparingTo("1.5");
        assertThat(detail.annualRate().orElseThrow()).isEqualByComparingTo("19.5618");
    }

    @Test
    void readsTheDueDateUnderItsLabel() {
        List<NumberedLine> lines = List.of(line(319, "Pagar", 295, "antes", 325, "de:", 354),
                line(341, "mar.", 287, "15,", 323, "2024", 348));

        assertThat(BancolombiaCardExtras.newerDueDate(lines, SHA).orElseThrow().value()).isEqualTo("2024-03-15");
    }

    @Test
    void theOlderCouponGivesADateOnlyWhenItIsARealOne() {
        NumberedLine coupon = line(382, "$", 70, "100.00", 76, "$", 210, "200.00", 216, "15/03/2024", 365);
        NumberedLine empty = line(382, "$", 70, "0.00", 76, "$", 210, "0.00", 216, "00/00/0000", 365);

        assertThat(BancolombiaCardExtras.legacyDueDate(List.of(coupon), SHA).orElseThrow().value())
                .isEqualTo("2024-03-15");
        assertThat(BancolombiaCardExtras.legacyDueDate(List.of(empty), SHA)).isEmpty();
    }

    /** A line from pairs of text and x. */
    private static NumberedLine line(double y, Object... textAndX) {
        List<TextWord> words = new ArrayList<>();
        for (int i = 0; i < textAndX.length; i += 2) {
            words.add(new TextWord((String) textAndX[i], (Integer) textAndX[i + 1], y, 10, 7));
        }
        return new NumberedLine(1, (int) y, new TextLine(y, words));
    }
}
