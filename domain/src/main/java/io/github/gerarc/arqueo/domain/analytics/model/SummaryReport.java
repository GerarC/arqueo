package io.github.gerarc.arqueo.domain.analytics.model;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import java.util.Currency;
import java.util.List;

/** Everything the summary view shows for one currency and range. Amounts are in the report currency. */
public record SummaryReport(Currency currency, DateRange range, FlowTotals totals, List<MonthlyFlow> monthly,
        List<DailyFlow> daily, List<RankedMovement> topOutflows, List<RankedMovement> topInflows,
        List<KindVolume> volumeByKind, List<AccountPosition> positions, int internalCount) {
}
