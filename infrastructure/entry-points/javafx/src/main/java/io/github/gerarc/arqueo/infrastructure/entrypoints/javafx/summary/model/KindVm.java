package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.math.BigDecimal;

/** A row of the volume by kind table. */
public record KindVm(io.github.gerarc.arqueo.domain.analytics.model.FlowKind kind, String kindLabel, int count,
        BigDecimal volume) {
}
