package io.github.gerarc.arqueo.application.movement.extension;

import io.github.gerarc.arqueo.domain.classification.api.FindPluginClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.FindManualClassificationServicePort;
import io.github.gerarc.arqueo.domain.classification.api.CheckMovementExistsServicePort;
import io.github.gerarc.arqueo.domain.data.extension.EntityWriter;
import io.github.gerarc.arqueo.domain.classification.api.ClassifyMovementServicePort;
import io.github.gerarc.arqueo.domain.classification.model.ClassificationOrigin;
import io.github.gerarc.arqueo.domain.classification.model.ClassifyMovementCommand;
import io.github.gerarc.arqueo.domain.classification.model.MovementClassification;
import io.github.gerarc.arqueo.domain.data.exception.DataQueryException;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static io.github.gerarc.arqueo.domain.data.utils.constants.DataConstants.ENTITY_MOVEMENT;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.BAD_VALUE;
import static io.github.gerarc.arqueo.domain.data.utils.constants.DataErrorConstants.CONFLICT;

/**
 * The editable part of a movement: its type and category, set as a plugin classification through the use case of the
 * application. Rules never overwrite it and clearing it lets the rules decide again; a classification the user set by
 * hand wins, so writing over one is a conflict.
 */
public final class MovementWriter implements EntityWriter {

    private static final String TYPE = "type";
    private static final String CATEGORY = "categoryId";

    private final ClassifyMovementServicePort classify;
    private final CheckMovementExistsServicePort movements;
    private final FindManualClassificationServicePort manualChoices;
    private final FindPluginClassificationServicePort pluginChoices;

    public MovementWriter(ClassifyMovementServicePort classify, CheckMovementExistsServicePort movements,
            FindManualClassificationServicePort manualChoices, FindPluginClassificationServicePort pluginChoices) {
        this.classify = Objects.requireNonNull(classify, "classify");
        this.movements = Objects.requireNonNull(movements, "movements");
        this.manualChoices = Objects.requireNonNull(manualChoices, "manualChoices");
        this.pluginChoices = Objects.requireNonNull(pluginChoices, "pluginChoices");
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
        return movements.movementExists(uuid(id, "id"));
    }

    @Override
    public Map<String, String> current(String id) {
        Map<String, String> state = new HashMap<>();
        pluginChoices.findPluginClassification(uuid(id, "id")).ifPresent((MovementClassification manual) -> {
            manual.type().ifPresent(type -> state.put(TYPE, type.name()));
            manual.categoryId().ifPresent(category -> state.put(CATEGORY, category.toString()));
        });
        return state;
    }

    @Override
    public void apply(String id, Map<String, String> values) {
        Optional<TransactionType> type = Optional.ofNullable(values.get(TYPE)).map(MovementWriter::type);
        Optional<UUID> category = Optional.ofNullable(values.get(CATEGORY)).map(text -> uuid(text, CATEGORY));
        UUID movement = uuid(id, "id");
        if (manualChoices.findManualClassification(movement).isPresent()) {
            throw new DataQueryException(CONFLICT, ENTITY_MOVEMENT, id);
        }
        classify.classifyMovement(new ClassifyMovementCommand(movement, type, category, ClassificationOrigin.PLUGIN));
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
