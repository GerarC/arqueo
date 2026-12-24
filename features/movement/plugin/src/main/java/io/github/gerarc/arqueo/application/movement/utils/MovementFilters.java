package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;

import java.math.BigDecimal;

/**
 * Applies a {@link MovementFilter}. Pure.
 *
 * <p>The text matches when the comparison key of the description (see {@code TextNormalizer.key})
 * contains the comparison key of the text. {@code ALL} keeps every amount including zero,
 * {@code INFLOWS} keeps amounts above zero and {@code OUTFLOWS} amounts below zero, so a zero amount only
 * appears under {@code ALL}. The amount limits compare the absolute amount, so "at least 100" keeps both a
 * deposit and a payment of 100. The anomaly flag of the view is decided before filtering (see
 * {@link AnomalyDetector}).
 */
public final class MovementFilters {

    private MovementFilters() {
    }

    public static boolean matches(MovementView view, MovementFilter filter) {
        return matchesDirection(view.amount().signum(), filter.direction())
                && filter.text().map(text -> matchesText(view.description(), text)).orElse(true)
                && (filter.types().isEmpty() || filter.types().contains(view.type()))
                && filter.minAmount().map(min -> magnitude(view).compareTo(min) >= 0).orElse(true)
                && filter.maxAmount().map(max -> magnitude(view).compareTo(max) <= 0).orElse(true)
                && filter.category().map(wanted -> wanted.categoryId().equals(view.categoryId())).orElse(true)
                && !(filter.excludeInternal() && view.internalTransfer())
                && !(filter.anomaliesOnly() && !view.anomaly());
    }

    private static BigDecimal magnitude(MovementView view) {
        return view.amount().amount().abs();
    }

    private static boolean matchesDirection(int signum, MovementDirection direction) {
        return switch (direction) {
            case ALL -> true;
            case INFLOWS -> signum > 0;
            case OUTFLOWS -> signum < 0;
        };
    }

    private static boolean matchesText(String description, String text) {
        String wanted = TextNormalizer.key(text);
        return wanted.isEmpty() || TextNormalizer.key(description).contains(wanted);
    }
}
