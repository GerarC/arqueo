package io.github.gerarc.arqueo.application.movement.utils.constants;

import io.github.gerarc.arqueo.application.movement.utils.MovementListBuilder;

/** Constants of {@link MovementListBuilder}. */
public final class MovementListBuilderConstants {

    private MovementListBuilderConstants() {
    }

    /** Upper bound of rows in one result; beyond it the result is marked truncated. */
    public static final int MAX_ROWS = 5000;
}
