package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;

/**
 * What undoing the changes of one actor did.
 *
 * @param undone    how many changes were reverted
 * @param conflicts the changes that were left because the data was changed since (as {@code entity:id})
 */
public record UndoResult(int undone, List<String> conflicts) {

    public UndoResult {
        conflicts = List.copyOf(conflicts);
    }
}
