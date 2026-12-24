package io.github.gerarc.arqueo.domain.analytics.model;

import java.math.BigDecimal;

/** A rate an account pays, percent effective annual; the detail is empty for the account itself. */
public record AccountRate(String detail, BigDecimal percent) {
}
