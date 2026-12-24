package io.github.gerarc.arqueo.application.tax.service;

import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.statement.model.StatementOverview;
import java.util.Currency;
import java.util.List;
import java.util.Map;

/** The money that moved during a year, by currency. */
public interface YearFlows {

    /** The flows of every currency that has a statement touching the year. */
    Map<Currency, List<FlowRow>> load(int year, List<StatementOverview> overviews);
}
