package io.github.gerarc.arqueo.uikit.component.organism.utils;

import java.text.NumberFormat;
import java.util.Locale;

/** Short axis labels: 3,000,000 becomes "3M" and 1,500 becomes "1.5K", so the labels never crowd the axis. */
public final class CompactNumbers {

    private static final NumberFormat SHORT = NumberFormat.getCompactNumberInstance(Locale.ROOT,
            NumberFormat.Style.SHORT);

    static {
        SHORT.setMaximumFractionDigits(1);
    }

    private CompactNumbers() {
    }

    public static synchronized String format(Number value) {
        return SHORT.format(value);
    }
}
