package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.math.BigDecimal;

/**
 * What the selected accounts hold at the end of the range: the net (assets minus debts, a card in debt subtracts), the
 * assets and the debts, the last two positive.
 */
public record BalanceVm(BigDecimal net, BigDecimal assets, BigDecimal debts) {
}
