package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.recurring.model;

import java.math.BigDecimal;
import java.util.List;

/** The projected balance over one horizon, with its lowest point and the days spent below zero. */
public record ProjectionVm(int horizonDays, List<PointVm> points, BigDecimal minimum, int negativeDays) {
}
