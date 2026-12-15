package io.github.gerarc.arqueo.pluginapi.domain.report.model;

import java.math.BigDecimal;
import java.time.YearMonth;

/**
 * One month of a summary.
 *
 * @param month   the month
 * @param income  money in
 * @param expense money out, as a negative number
 * @param net     income plus expense
 */
public record MonthInfo(YearMonth month, BigDecimal income, BigDecimal expense, BigDecimal net) {
}
