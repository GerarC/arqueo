package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.PaymentVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model.ProjectionVm;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;

/**
 * What the Recurring view shows for one currency and range.
 *
 * @param currency        the currency of the ledger
 * @param empty           whether nothing came back in the range
 * @param payments        the recurring movements, the most frequent first
 * @param startingBalance the balance the projection starts from
 * @param projections     the projection for each horizon (30, 60, 90, 180 and 360 days), shortest first
 */
public record RecurringVm(Currency currency, boolean empty, List<PaymentVm> payments, BigDecimal startingBalance,
        List<ProjectionVm> projections, List<ChangeVm> changes) {
}
