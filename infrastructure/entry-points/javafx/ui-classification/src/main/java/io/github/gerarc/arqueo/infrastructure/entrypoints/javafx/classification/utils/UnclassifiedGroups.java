package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.utils;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.model.UnclassifiedGroup;
import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.classification.viewmodel.UnclassifiedVm;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

/** Groups the unclassified movements by description, the most repeated first. */
public final class UnclassifiedGroups {

    private UnclassifiedGroups() {
    }

    public static List<UnclassifiedGroup> of(List<UnclassifiedVm> rows) {
        return rows.stream()
                .sorted(Comparator.comparing(UnclassifiedVm::date).reversed())
                .collect(Collectors.groupingBy(UnclassifiedVm::description, LinkedHashMap::new, Collectors.toList()))
                .entrySet().stream()
                .map(entry -> new UnclassifiedGroup(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt((UnclassifiedGroup group) -> group.rows().size()).reversed())
                .toList();
    }
}
