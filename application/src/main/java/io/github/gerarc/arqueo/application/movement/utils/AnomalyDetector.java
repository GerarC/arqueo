package io.github.gerarc.arqueo.application.movement.utils;

import static io.github.gerarc.arqueo.application.movement.utils.constants.AnomalyDetectorConstants.MAD_SCALE;
import static io.github.gerarc.arqueo.application.movement.utils.constants.AnomalyDetectorConstants.MEAN_DEVIATION_SCALE;
import static io.github.gerarc.arqueo.application.movement.utils.constants.AnomalyDetectorConstants.MIN_SAMPLES;
import static io.github.gerarc.arqueo.application.movement.utils.constants.AnomalyDetectorConstants.ROBUST_LIMIT;

import io.github.gerarc.arqueo.application.movement.model.Threshold;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Finds the movements whose amount is unusually large for their kind (ADR 0027). Pure.
 *
 * <p>An amount is an anomaly when its absolute value is above the median plus ROBUST_LIMIT robust deviations of
 * the absolute amounts of its group: the movements with the same description key (digits ignored), direction and
 * currency. The robust deviation is the median absolute deviation (so one huge amount cannot hide itself by
 * inflating the spread, as it does with the mean and the standard deviation); when more than half of the amounts are
 * equal and that deviation is zero, the mean absolute deviation is used instead. A group needs at least MIN_SAMPLES
 * movements and some spread. A movement whose description
 * group is too small or has no spread is compared with its type group instead (same type, direction and currency),
 * unless its type is still {@code UNCLASSIFIED}. The detector only knows the movements it is given, so a short range
 * has less to compare with.
 */
public final class AnomalyDetector {

    private AnomalyDetector() {
    }

    /** The ids of the movements of the list that are anomalies. */
    public static Set<UUID> anomalies(List<MovementView> views) {
        Set<UUID> flagged = new HashSet<>();
        Set<UUID> decided = new HashSet<>();
        Map<String, List<MovementView>> byDescription = new LinkedHashMap<>();
        Map<String, List<MovementView>> byType = new LinkedHashMap<>();
        for (MovementView view : views) {
            if (view.amount().signum() == 0) {
                continue;
            }
            String tail = "|" + view.amount().currency().getCurrencyCode() + "|" + (view.amount().signum() > 0);
            byDescription.computeIfAbsent(DescriptionKey.of(view.description()) + tail, _ -> new ArrayList<>())
                    .add(view);
            if (view.type() != TransactionType.UNCLASSIFIED) {
                byType.computeIfAbsent(view.type() + tail, _ -> new ArrayList<>()).add(view);
            }
        }
        for (List<MovementView> group : byDescription.values()) {
            Threshold threshold = threshold(group);
            if (threshold != null) {
                group.forEach(view -> decided.add(view.movementId()));
                group.stream().filter(threshold::exceeds).forEach(view -> flagged.add(view.movementId()));
            }
        }
        for (List<MovementView> group : byType.values()) {
            List<MovementView> undecided = group.stream().filter(view -> !decided.contains(view.movementId())).toList();
            if (undecided.isEmpty()) {
                continue;
            }
            Threshold threshold = threshold(group);
            if (threshold != null) {
                undecided.stream().filter(threshold::exceeds).forEach(view -> flagged.add(view.movementId()));
            }
        }
        return flagged;
    }

    /** The limit of a group, or null when it is too small or all its amounts are the same. */
    private static Threshold threshold(List<MovementView> group) {
        if (group.size() < MIN_SAMPLES) {
            return null;
        }
        double[] amounts = group.stream().mapToDouble(view -> view.amount().amount().abs().doubleValue()).toArray();
        double median = median(amounts);
        double[] distances = Arrays.stream(amounts).map(amount -> Math.abs(amount - median)).toArray();
        double deviation = median(distances) * MAD_SCALE;
        if (deviation == 0) {
            deviation = Arrays.stream(distances).average().orElse(0) * MEAN_DEVIATION_SCALE;
        }
        return deviation == 0 ? null : new Threshold(median + ROBUST_LIMIT * deviation);
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        int middle = sorted.length / 2;
        return sorted.length % 2 == 1 ? sorted[middle] : (sorted[middle - 1] + sorted[middle]) / 2;
    }
}
