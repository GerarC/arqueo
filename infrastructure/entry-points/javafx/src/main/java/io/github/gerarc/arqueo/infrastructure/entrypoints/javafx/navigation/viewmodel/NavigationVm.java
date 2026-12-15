package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.viewmodel;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.NavNode;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.navigation.model.YearGroup;
import io.github.gerarc.arqueo.uikit.component.organism.model.RowContent;

import java.util.List;
import java.util.Map;

/**
 * The tree to show: years newest first, each with its institutions, each with its accounts. {@code rows} holds the
 * texts of every row (avatar, lines, count), keyed by node (nodes are equal by identity of what they stand for, not
 * by their texts).
 */
public record NavigationVm(List<YearGroup> years, Map<NavNode, RowContent> rows) {

    public NavigationVm {
        years = List.copyOf(years);
        rows = Map.copyOf(rows);
    }

    public boolean isEmpty() {
        return years.isEmpty();
    }
}
