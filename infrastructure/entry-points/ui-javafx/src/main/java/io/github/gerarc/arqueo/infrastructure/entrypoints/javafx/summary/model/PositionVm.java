package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.summary.model;

import java.util.List;

/** The cumulative net of one account, one point per month (dated on the last day of the month). */
public record PositionVm(String accountLabel, List<PointVm> points) {

    public PositionVm {
        points = List.copyOf(points);
    }
}
