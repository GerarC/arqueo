package io.github.gerarc.arqueo.application.transfer.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;

public record Group(Currency currency, LocalDate date, BigDecimal absolute) {
}
