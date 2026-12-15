package io.github.gerarc.arqueo.pluginapi.domain.report.model;

import io.github.gerarc.arqueo.pluginapi.domain.report.model.MonthInfo;
import java.math.BigDecimal;
import java.util.List;

/**
 * The summary of a period.
 *
 * @param currency ISO 4217 code
 * @param income   total money in
 * @param expense  total money out, as a negative number
 * @param net      income plus expense
 * @param monthly  the same figures month by month, oldest first
 */
public record SummaryInfo(String currency, BigDecimal income, BigDecimal expense, BigDecimal net,
        List<MonthInfo> monthly) {

    public SummaryInfo {
        monthly = List.copyOf(monthly);
    }
}
