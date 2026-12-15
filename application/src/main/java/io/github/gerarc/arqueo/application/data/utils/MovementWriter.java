package io.github.gerarc.arqueo.application.data.utils;

import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.classification.spi.MovementClassificationQueryPort;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_MOVEMENT;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;

/**
 * The editable part of a movement: its type and category, set as a manual classification through the use case of the
 * application (so rules never overwrite it, and clearing it lets the rules decide again).
 */
public final class MovementWriter implements EntityWriter {

    private static final String TYPE = "type";
    private static final String CATEGORY = "categoryId";

    private final ClassifyMovementServicePort classify;
    private final MovementClassificationQueryPort queries;

    public MovementWriter(ClassifyMovementServicePort classify, MovementClassificationQueryPort queries) {
        this.classify = Objects.requireNonNull(classify, "classify");
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public String entity() {
        return ENTITY_MOVEMENT;
    }

    @Override
    public Set<String> editableFields() {
        return Set.of(TYPE, CATEGORY);
    }

    @Override
    public boolean exists(String id) {
        return queries.movementExists(uuid(id, "id"));
    }

    @Override
    public Map<String, String> current(String id) {
        Map<String, String> state = new HashMap<>();
        queries.findManual(uuid(id, "id")).ifPresent((MovementClassification manual) -> {
            manual.type().ifPresent(type -> state.put(TYPE, type.name()));
            manual.categoryId().ifPresent(category -> state.put(CATEGORY, category.toString()));
        });
        return state;
    }

    @Override
    public void apply(String id, Map<String, String> values) {
        Optional<TransactionType> type = Optional.ofNullable(values.get(TYPE)).map(MovementWriter::type);
        Optional<UUID> category = Optional.ofNullable(values.get(CATEGORY)).map(text -> uuid(text, CATEGORY));
        classify.classifyMovement(new ClassifyMovementCommand(uuid(id, "id"), type, category));
    }

    private static TransactionType type(String text) {
        try {
            return TransactionType.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new DataQueryException(BAD_VALUE, TYPE);
        }
    }

    private static UUID uuid(String text, String field) {
        try {
            return UUID.fromString(text);
        } catch (IllegalArgumentException e) {
            throw new DataQueryException(BAD_VALUE, field);
        }
    }
}
