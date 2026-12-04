package io.github.gerarc.arqueo.domain.analytics.spi;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;

import java.util.Currency;
import java.util.List;

/** Pure reads for the analytics. */
public interface AnalyticsQueryPort {

    /** The live movements of the currency booked inside the inclusive range. */
    List<FlowRow> findFlowRows(Currency currency, DateRange range);
}
