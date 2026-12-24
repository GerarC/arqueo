package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.Currency;
import java.util.List;

/** The live movements of a currency booked inside the inclusive range. */
public interface ListFlowRowsServicePort {

    List<FlowRow> listFlowRows(Currency currency, DateRange range);
}
