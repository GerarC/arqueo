package io.github.gerarc.arqueo.application.planning.utils;

import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.planning.model.CategoryChange;
import io.github.gerarc.arqueo.domain.planning.model.SpendingDriver;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Breaks the change of each category down by description, from the same expense rows the category totals come
 * from, so the lines of a category add up to its figures.
 */
public final class SpendingDriverCalculator {

    private SpendingDriverCalculator() {
    }

    public static List<CategoryChange> explain(List<CategoryChange> changes, List<FlowRow> current,
            List<FlowRow> previous) {
        Map<Optional<UUID>, List<FlowRow>> now = expensesByCategory(current);
        Map<Optional<UUID>, List<FlowRow>> before = expensesByCategory(previous);
        return changes.stream().map(change -> new CategoryChange(change.categoryId(), change.spending(),
                drivers(now.getOrDefault(change.categoryId(), List.of()),
                        before.getOrDefault(change.categoryId(), List.of()), change.spending().current())))
                .toList();
    }

    private static Map<Optional<UUID>, List<FlowRow>> expensesByCategory(List<FlowRow> rows) {
        return rows.stream().filter(row -> FlowClassifier.classify(row) == FlowKind.EXPENSE)
                .collect(Collectors.groupingBy(FlowRow::categoryId));
    }

    private static List<SpendingDriver> drivers(List<FlowRow> current, List<FlowRow> previous, Money like) {
        Map<String, List<FlowRow>> now = byDescription(current);
        Map<String, List<FlowRow>> before = byDescription(previous);
        Set<String> keys = new LinkedHashSet<>(now.keySet());
        keys.addAll(before.keySet());
        List<SpendingDriver> drivers = new ArrayList<>();
        for (String key : keys) {
            List<FlowRow> in = now.getOrDefault(key, List.of());
            List<FlowRow> out = before.getOrDefault(key, List.of());
            String description = (in.isEmpty() ? out : in).getFirst().description();
            drivers.add(new SpendingDriver(description, spent(in, like), in.size(), spent(out, like), out.size()));
        }
        drivers.sort(Comparator.comparing((SpendingDriver driver) -> driver.difference().amount().abs()).reversed());
        return drivers;
    }

    private static Map<String, List<FlowRow>> byDescription(List<FlowRow> rows) {
        return rows.stream().collect(Collectors.groupingBy(row -> TextNormalizer.key(row.description()),
                LinkedHashMap::new, Collectors.toList()));
    }

    private static Money spent(List<FlowRow> rows, Money like) {
        return rows.stream().map(row -> row.amount().negate()).reduce(Money.zero(like.currency()), Money::plus);
    }
}
