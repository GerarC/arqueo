package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.List;

/**
 * What the Recurring view shows for one currency and range.
 *
 * @param currency        the currency of the ledger
 * @param empty           whether nothing came back in the range
 * @param payments        the recurring movements, the most frequent first
 * @param startingBalance the balance the projection starts from
 * @param projections     the projection for each horizon (30, 60 and 90 days), shortest first
 */
public record RecurringVm(Currency currency, boolean empty, List<PaymentVm> payments, BigDecimal startingBalance,
        List<ProjectionVm> projections) {

    /** One recurring movement. */
    public record PaymentVm(String description, int occurrences, String firstText, String lastText,
            BigDecimal average, String cadenceText) {
    }

    /** The projected balance over one horizon, with its lowest point and the days spent below zero. */
    public record ProjectionVm(int horizonDays, List<PointVm> points, BigDecimal minimum, int negativeDays) {
    }

    /** One point of the projected balance line. */
    public record PointVm(LocalDate date, double value) {
    }
}
