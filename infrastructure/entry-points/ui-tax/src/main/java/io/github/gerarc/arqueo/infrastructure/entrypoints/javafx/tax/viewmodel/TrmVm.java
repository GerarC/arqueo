package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.tax.viewmodel;

import java.math.BigDecimal;
import java.util.Currency;

/** An exchange rate of 31 December as the screen shows it. */
public record TrmVm(Currency currency, BigDecimal rate, String currencyText, String rateText) {
}
