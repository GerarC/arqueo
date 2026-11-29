package io.github.gerarc.arqueo.domain.analytics.model;

import java.util.List;
import java.util.UUID;

/** The month-by-month cumulative net movement of one account inside the range. */
public record AccountPosition(UUID accountId, List<PositionPoint> points) {
}
