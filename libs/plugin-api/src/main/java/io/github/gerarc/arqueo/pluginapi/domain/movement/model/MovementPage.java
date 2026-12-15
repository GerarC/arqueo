package io.github.gerarc.arqueo.pluginapi.domain.movement.model;

import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementInfo;
import java.util.List;

/**
 * The result of a movement request.
 *
 * @param rows      the movements
 * @param truncated true when there are more movements than were returned
 */
public record MovementPage(List<MovementInfo> rows, boolean truncated) {

    public MovementPage {
        rows = List.copyOf(rows);
    }
}
