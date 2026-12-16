package io.github.gerarc.arqueo.domain.data.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A batch of writes that is bigger than the user's threshold and waits for the user to confirm it. Nothing of it has
 * been applied.
 *
 * @param id      identifies it for the answer
 * @param at      when the plugin asked
 * @param command what would be applied
 */
public record PendingWrite(UUID id, Instant at, SaveEntitiesCommand command) {

    public PendingWrite {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(at, "at");
        Objects.requireNonNull(command, "command");
    }

    /** Who asked. */
    public String actor() {
        return command.actor();
    }

    /** How many changes it holds. */
    public int size() {
        return command.size();
    }
}
