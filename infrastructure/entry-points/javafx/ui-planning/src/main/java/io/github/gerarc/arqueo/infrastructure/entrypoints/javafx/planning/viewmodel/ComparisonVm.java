package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel;

import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.Currency;
import java.util.List;

/** What the comparison tab shows: the two ranges, the key figures and the spending per category. */
public record ComparisonVm(Currency currency, boolean empty, String currentRange, String previousRange, DateRange current,
        List<FigureChangeVm> figures, Double currentSavingsRate, Double previousSavingsRate,
        List<CategoryChangeVm> categories) {
}
