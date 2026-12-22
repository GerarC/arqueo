package io.github.gerarc.arqueo.domain.analytics.api;

import io.github.gerarc.arqueo.domain.analytics.model.BankCostRow;
import io.github.gerarc.arqueo.domain.analytics.model.SummaryQuery;

import java.util.List;

/** What the banks paid and charged, per year and account. */
public interface GetBankCostReportServicePort {

    /** Rows of one currency, newest year first. */
    List<BankCostRow> getBankCostReport(SummaryQuery query);
}
