package io.github.gerarc.arqueo.pluginapi.domain.data.model;

import java.util.List;

/**
 * Several changes applied together: the saves first, then the deletes. If one fails none stays, and the user undoes the
 * whole batch with one step. A row may appear once in a batch.
 *
 * @param saves   creations (no id) and updates
 * @param deletes deletions
 */
public record SaveAllRequest(List<SaveRequest> saves, List<DeleteRequest> deletes) {

    public SaveAllRequest {
        saves = List.copyOf(saves);
        deletes = List.copyOf(deletes);
    }
}
