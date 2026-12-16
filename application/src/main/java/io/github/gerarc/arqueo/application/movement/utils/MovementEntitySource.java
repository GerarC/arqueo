package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.application.data.utils.EntitySource;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import io.github.gerarc.arqueo.domain.data.model.EntityDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldDescriptor;
import io.github.gerarc.arqueo.domain.data.model.FieldType;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.EARLIEST_DAY;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.ENTITY_MOVEMENT;
import static io.github.gerarc.arqueo.application.data.utils.constants.DataConstants.LATEST_DAY;

/**
 * The movements of every account as the application shows them (one row per movement, with its primary description
 * and its effective type), not the rows of the tables.
 */
public final class MovementEntitySource implements EntitySource {

    private static final EntityDescriptor DESCRIPTOR = new EntityDescriptor(ENTITY_MOVEMENT, List.of(
            FieldDescriptor.of("id", FieldType.ID),
            FieldDescriptor.of("accountId", FieldType.ID),
            FieldDescriptor.of("date", FieldType.DATE),
            FieldDescriptor.amount("amount", "currency"),
            FieldDescriptor.of("currency", FieldType.TEXT),
            FieldDescriptor.sensitive("description", FieldType.TEXT),
            FieldDescriptor.of("type", FieldType.ENUM),
            FieldDescriptor.of("categoryId", FieldType.ID),
            FieldDescriptor.of("internalTransfer", FieldType.BOOLEAN),
            FieldDescriptor.of("anomaly", FieldType.BOOLEAN)));

    private final ListAllMovementsServicePort movements;

    public MovementEntitySource(ListAllMovementsServicePort movements) {
        this.movements = Objects.requireNonNull(movements, "movements");
    }

    @Override
    public EntityDescriptor descriptor() {
        return DESCRIPTOR;
    }

    @Override
    public List<Map<String, Object>> rows() {
        return movements.listAllMovements(new MovementQuery(Optional.empty(), new DateRange(EARLIEST_DAY, LATEST_DAY),
                MovementFilter.none())).rows().stream().map(MovementEntitySource::row).toList();
    }

    private static Map<String, Object> row(MovementView view) {
        Map<String, Object> row = new HashMap<>();
        row.put("id", view.movementId().toString());
        row.put("accountId", view.accountId().toString());
        row.put("date", view.date());
        row.put("amount", view.amount().amount());
        row.put("currency", view.amount().currency().getCurrencyCode());
        row.put("description", view.description());
        row.put("type", view.type().name());
        view.categoryId().ifPresent(category -> row.put("categoryId", category.toString()));
        row.put("internalTransfer", view.internalTransfer());
        row.put("anomaly", view.anomaly());
        return row;
    }
}
