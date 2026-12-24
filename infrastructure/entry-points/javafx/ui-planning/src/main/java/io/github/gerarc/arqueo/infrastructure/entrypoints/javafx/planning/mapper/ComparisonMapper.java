package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.mapper;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.SpendingDriverVm;
import io.github.gerarc.arqueo.domain.classification.model.Category;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.planning.model.CategoryChange;
import io.github.gerarc.arqueo.domain.planning.model.MoneyChange;
import io.github.gerarc.arqueo.domain.planning.model.PeriodComparison;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.shared.mapper.CategoryNames;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.DisplayFormats;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.i18n.Messages;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.CategoryChangeVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.ComparisonVm;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.planning.viewmodel.FigureChangeVm;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Turns a period comparison into the view model of the comparison tab, resolving the category labels. */
public final class ComparisonMapper {

    private final Messages messages;
    private final DisplayFormats formats;

    public ComparisonMapper(Messages messages, DisplayFormats formats) {
        this.messages = messages;
        this.formats = formats;
    }

    public ComparisonVm map(PeriodComparison comparison, List<Category> categories) {
        CategoryNames names = new CategoryNames(messages);
        names.update(categories);
        Map<UUID, String> labels = new HashMap<>();
        for (Category category : categories) {
            labels.put(category.id(), names.display(category));
        }
        List<FigureChangeVm> figures = List.of(
                figure("summary.kpi.income", comparison.income(), true),
                figure("summary.kpi.expense", comparison.spending(), false),
                figure("summary.kpi.net", comparison.net(), true),
                figure("profile.kpi.costs", comparison.costs(), false));
        boolean empty = figures.stream().allMatch(f -> f.current() == 0 && f.previous() == 0);
        return new ComparisonVm(comparison.currency(), empty, range(comparison.current()),
                range(comparison.previous()), comparison.current(), figures, number(comparison.currentSavingsRate()),
                number(comparison.previousSavingsRate()),
                comparison.spendingByCategory().stream().map(change -> category(change, labels)).toList());
    }

    private static FigureChangeVm figure(String labelKey, MoneyChange change, boolean upIsGood) {
        return new FigureChangeVm(labelKey, change.current().amount().doubleValue(),
                change.previous().amount().doubleValue(), change.difference().amount().doubleValue(),
                number(change.ratio()), upIsGood);
    }

    private CategoryChangeVm category(CategoryChange change, Map<UUID, String> labels) {
        String label = change.categoryId().map(id -> labels.getOrDefault(id, messages.get("profile.uncategorised")))
                .orElseGet(() -> messages.get("profile.uncategorised"));
        MoneyChange spending = change.spending();
        return new CategoryChangeVm(change.categoryId(), label, spending.current().amount().doubleValue(),
                spending.previous().amount().doubleValue(), spending.difference().amount().doubleValue(),
                number(spending.ratio()), change.drivers().stream().map(driver -> new SpendingDriverVm(
                        driver.description(), driver.current().amount().doubleValue(), driver.currentCount(),
                        driver.previous().amount().doubleValue(), driver.previousCount(),
                        driver.difference().amount().doubleValue())).toList());
    }

    private String range(DateRange range) {
        return formats.date(range.from()) + " - " + formats.date(range.to());
    }

    private static Double number(Optional<BigDecimal> value) {
        return value.map(BigDecimal::doubleValue).orElse(null);
    }
}
