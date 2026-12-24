package io.github.gerarc.arqueo.application.tax.utils;

import io.github.gerarc.arqueo.domain.tax.model.TaxWarning;
import java.util.List;

/** Joins lists of warnings. */
public final class TaxWarnings {

    private TaxWarnings() {
    }

    /** Appends the warnings the target does not have yet. */
    public static void addMissing(List<TaxWarning> target, List<TaxWarning> source) {
        for (TaxWarning warning : source) {
            if (!target.contains(warning)) {
                target.add(warning);
            }
        }
    }
}
