package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.portfolio.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * The positions of one kind (shares, funds or cash) with their value and gain; the gain is null when none of them
 * has a cost to compare with.
 */
public record SectionVm(
        String kind,
        String title,
        BigDecimal value,
        BigDecimal gain,
        BigDecimal gainPercent,
        List<HoldingVm> holdings) {
}
