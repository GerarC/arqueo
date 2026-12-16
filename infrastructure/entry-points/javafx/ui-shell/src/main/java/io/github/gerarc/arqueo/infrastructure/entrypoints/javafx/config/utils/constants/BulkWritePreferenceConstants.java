package io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.utils.constants;

import io.github.gerarc.arqueo.infrastructure.entrypoints.javafx.config.BulkWritePreference;

/** Constants of {@link BulkWritePreference}. */
public final class BulkWritePreferenceConstants {

    private BulkWritePreferenceConstants() {
    }

    public static final String KEY = "plugins.bulkWriteThreshold";
    /** Rows a plugin may change in one batch without asking, until the user says otherwise. */
    public static final int DEFAULT = 100;
    public static final int MIN = 1;
    public static final int MAX = 1_000;
}
