package io.github.gerarc.arqueo.domain.data.model;

import java.util.List;
import java.util.Objects;

/**
 * Several changes of one actor that are applied together: the saves first, then the deletes. If one fails none stays.
 * The whole batch is one entry of the change log.
 *
 * @param actor   who asks: {@code app}, or the id of a plugin
 * @param saves   the creations and updates; each must name the same actor
 * @param deletes the deletions; each must name the same actor
 */
public record SaveEntitiesCommand(String actor, List<SaveEntityCommand> saves, List<DeleteEntityCommand> deletes) {

    public SaveEntitiesCommand {
        Objects.requireNonNull(actor, "actor");
        saves = List.copyOf(saves);
        deletes = List.copyOf(deletes);
        if (saves.stream().anyMatch(save -> !save.actor().equals(actor))
                || deletes.stream().anyMatch(delete -> !delete.actor().equals(actor))) {
            throw new IllegalArgumentException("every change of a batch names the actor of the batch");
        }
    }

    /** How many changes the batch holds. */
    public int size() {
        return saves.size() + deletes.size();
    }
}
