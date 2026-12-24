package io.github.gerarc.arqueo.application.data.service.impl;

import io.github.gerarc.arqueo.application.data.service.EntityChangeApplier;
import io.github.gerarc.arqueo.application.data.utils.BatchChangeCodec;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.data.model.ChangeOperation;
import io.github.gerarc.arqueo.domain.data.model.ChangeRecord;
import io.github.gerarc.arqueo.domain.data.model.DeleteEntityCommand;
import io.github.gerarc.arqueo.domain.data.model.SaveEntityCommand;
import io.github.gerarc.arqueo.domain.data.extension.EntityWriter;
import io.github.gerarc.arqueo.domain.shared.exception.DomainException;
import io.github.gerarc.arqueo.domain.shared.spi.ClockPort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_EDITABLE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.NOT_FOUND;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.UNKNOWN_FIELD;

/**
 * Applies and reverts single changes through the writers, returning what was done as a change record (not stored here).
 * Every use case that writes, and the undo, go through it so the rules about fields, existence and values are one.
 */
public final class DefaultEntityChangeApplier implements EntityChangeApplier {

    private final List<EntityWriter> writers;
    private final ClockPort clock;

    public DefaultEntityChangeApplier(List<EntityWriter> writers, ClockPort clock) {
        // Kept as given, not copied: it is a live view of what the plugins contribute, and plugins that start after
        // this one must still be seen.
        this.writers = java.util.Objects.requireNonNull(writers, "writers");
        this.clock = clock;
    }

    /** Creates (no id) or updates one row. */
    @Override
    public ChangeRecord save(SaveEntityCommand command) {
        EntityWriter writer = writer(command.entity());
        for (String field : command.values().keySet()) {
            if (!writer.editableFields().contains(field)) {
                throw new DataQueryException(UNKNOWN_FIELD, command.entity(), field);
            }
        }
        if (command.id().isEmpty()) {
            if (!writer.creatable()) {
                throw new DataQueryException(NOT_FOUND, command.entity());
            }
            String id = guarded(command.entity(), () -> writer.create(command.values()));
            return record(command.actor(), command.entity(), id, ChangeOperation.CREATE, Map.of(), writer.current(id));
        }
        String id = command.id().get();
        if (!writer.exists(id)) {
            throw new DataQueryException(NOT_FOUND, command.entity(), id);
        }
        Map<String, String> before = writer.current(id);
        Map<String, String> wanted = new HashMap<>(before);
        wanted.putAll(command.values());
        guarded(command.entity(), () -> {
            writer.apply(id, wanted);
            return id;
        });
        return record(command.actor(), command.entity(), id, ChangeOperation.UPDATE, before, writer.current(id));
    }

    /** Deletes one row. */
    @Override
    public ChangeRecord delete(DeleteEntityCommand command) {
        EntityWriter writer = writer(command.entity());
        if (!writer.deletable()) {
            throw new DataQueryException(NOT_EDITABLE, command.entity());
        }
        if (!writer.exists(command.id())) {
            throw new DataQueryException(NOT_FOUND, command.entity(), command.id());
        }
        Map<String, String> before = writer.current(command.id());
        guarded(command.entity(), () -> {
            writer.delete(command.id());
            return command.id();
        });
        return record(command.actor(), command.entity(), command.id(), ChangeOperation.DELETE, before, Map.of());
    }

    /**
     * Puts the row back as the change found it, when the row is still as the change left it.
     *
     * @return false when the row was changed by anyone else since, or the entity cannot take the change back
     */
    @Override
    public boolean revert(ChangeRecord change) {
        if (change.operation() == ChangeOperation.BATCH) {
            List<ChangeRecord> parts = BatchChangeCodec.decode(change);
            if (!parts.stream().allMatch(this::canRevert)) {
                return false;
            }
            for (int i = parts.size() - 1; i >= 0; i--) {
                undo(parts.get(i));
            }
            return true;
        }
        if (!canRevert(change)) {
            return false;
        }
        undo(change);
        return true;
    }

    private boolean canRevert(ChangeRecord change) {
        EntityWriter writer = writers.stream().filter(candidate -> candidate.entity().equals(change.entity()))
                .findFirst().orElse(null);
        if (writer == null) {
            return false;
        }
        return switch (change.operation()) {
            case UPDATE -> writer.exists(change.entityId()) && writer.current(change.entityId()).equals(change.after());
            case CREATE -> writer.deletable() && writer.exists(change.entityId())
                    && writer.current(change.entityId()).equals(change.after());
            case DELETE -> writer.creatable() && !writer.exists(change.entityId());
            case BATCH -> false;
        };
    }

    private void undo(ChangeRecord change) {
        EntityWriter writer = writer(change.entity());
        switch (change.operation()) {
            case UPDATE -> writer.apply(change.entityId(), change.before());
            case CREATE -> writer.delete(change.entityId());
            case DELETE -> writer.create(change.before());
            case BATCH -> throw new IllegalStateException("a batch is undone part by part");
        }
    }

    private EntityWriter writer(String entity) {
        return writers.stream().filter(candidate -> candidate.entity().equals(entity)).findFirst()
                .orElseThrow(() -> new DataQueryException(NOT_EDITABLE, entity));
    }

    private ChangeRecord record(String actor, String entity, String id, ChangeOperation operation,
            Map<String, String> before, Map<String, String> after) {
        return new ChangeRecord(UUID.randomUUID(), clock.now(), actor, entity, id, operation, before, after, false);
    }

    /** A rule of the use case that was broken becomes a bad value of the data layer, with the code kept. */
    private static String guarded(String entity, java.util.function.Supplier<String> action) {
        try {
            return action.get();
        } catch (DataQueryException e) {
            throw e;
        } catch (DomainException e) {
            throw new DataQueryException(BAD_VALUE, entity, e.code());
        }
    }
}
