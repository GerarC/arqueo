package io.github.gerarc.arqueo.uikit.component.organism.utils;

import java.math.BigDecimal;
import java.util.List;

/** Chooses the colour step of a heat map cell so that each step holds about the same number of cells. */
public final class HeatLevels {

    private HeatLevels() {
    }

    /**
     * The step (1 to {@code steps}) of a value among all the values that have data: its quartile when there are four
     * steps. One very large value does not wash out the rest, as it would if the steps were shares of the largest.
     *
     * @param sorted every value with data, smallest first
     */
    public static int quantile(BigDecimal value, List<BigDecimal> sorted, int steps) {
        if (sorted.isEmpty()) {
            return 1;
        }
        long rank = sorted.stream().filter(other -> other.compareTo(value) <= 0).count();
        int step = (int) Math.ceil(rank * (double) steps / sorted.size());
        return Math.max(1, Math.min(steps, step));
    }
}
