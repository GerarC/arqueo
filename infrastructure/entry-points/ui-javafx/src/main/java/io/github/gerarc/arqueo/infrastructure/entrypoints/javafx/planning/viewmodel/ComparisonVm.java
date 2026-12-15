package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import java.util.Currency;
import java.util.List;

/** What the comparison tab shows: the two ranges, the key figures and the spending per category. */
public record ComparisonVm(Currency currency, boolean empty, String currentRange, String previousRange,
        List<FigureChangeVm> figures, Double currentSavingsRate, Double previousSavingsRate,
        List<CategoryChangeVm> categories) {
}
