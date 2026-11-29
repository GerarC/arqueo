package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.shared.utils.DescriptionKey;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Finds the movements whose amount is unusually large for their kind (ADR 0027). Pure.
 *
 * <p>An amount is an anomaly when its absolute value is above the mean plus {@value #SIGMAS} standard deviations of
 * the absolute amounts of its group: the movements with the same description key (digits ignored), direction and
 * currency. A group needs at least {@value #MIN_SAMPLES} movements and some spread. A movement whose description
 * group is too small or has no spread is compared with its type group instead (same type, direction and currency),
 * unless its type is still {@code UNCLASSIFIED}. The detector only knows the movements it is given, so a short range
 * has less to compare with. Note that with the population standard deviation no value of a group of five or fewer can
 * be more than two deviations above the mean, so in practice a group needs six movements before it flags anything.
 */
public final class AnomalyDetector {

    /** How many standard deviations above the mean an amount must be. */
    public static final int SIGMAS = 2;
    /** Fewest movements a group needs to say what is usual. */
    public static final int MIN_SAMPLES = 3;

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
            byDescription.computeIfAbsent(DescriptionKey.of(view.description()) + tail, key -> new ArrayList<>())
                    .add(view);
            if (view.type() != TransactionType.UNCLASSIFIED) {
                byType.computeIfAbsent(view.type() + tail, key -> new ArrayList<>()).add(view);
            }
        }
        for (List<MovementView> group : byDescription.values()) {
            Threshold threshold = threshold(group);
            if (threshold != null) {
                group.forEach(view -> decided.add(view.movementId()));
                group.stream().filter(view -> threshold.exceeds(view)).forEach(view -> flagged.add(view.movementId()));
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
        double mean = 0;
        for (double amount : amounts) {
            mean += amount;
        }
        mean /= amounts.length;
        double variance = 0;
        for (double amount : amounts) {
            variance += (amount - mean) * (amount - mean);
        }
        double deviation = Math.sqrt(variance / amounts.length);
        return deviation == 0 ? null : new Threshold(mean + SIGMAS * deviation);
    }

    private record Threshold(double limit) {

        boolean exceeds(MovementView view) {
            return view.amount().amount().abs().doubleValue() > limit;
        }
    }
}
