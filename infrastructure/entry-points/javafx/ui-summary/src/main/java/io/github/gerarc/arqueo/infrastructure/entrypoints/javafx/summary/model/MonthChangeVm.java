package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.math.BigDecimal;

/**
 * The figures of the last two complete months. Expenses are positive.
 *
 * @param month    name of the later month
 * @param previous name of the month before
 */
public record MonthChangeVm(String month, String previous, BigDecimal income, BigDecimal previousIncome,
        BigDecimal expense, BigDecimal previousExpense, BigDecimal net, BigDecimal previousNet) {
}
