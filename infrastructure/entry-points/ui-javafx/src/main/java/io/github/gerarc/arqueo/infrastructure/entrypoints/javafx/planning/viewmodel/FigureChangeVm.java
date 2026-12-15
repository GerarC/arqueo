package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

/**
 * One figure in two periods. The ratio is null when the earlier figure is zero; {@code upIsGood} says whether a
 * rise is good news (income, net) or bad news (spending, costs).
 */
public record FigureChangeVm(String labelKey, double current, double previous, double difference, Double ratio,
        boolean upIsGood) {
}
