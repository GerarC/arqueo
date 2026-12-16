package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.application.movement.utils.MovementListBuilder;
import io.github.gerarc.arqueo.domain.movement.api.ListAllMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;

import java.util.Objects;

/** Finds every movement of one account, or of all accounts, in a range of days, without the cap of the table. */
public final class ListAllMovementsUseCase implements ListAllMovementsServicePort {

    private final MovementQueryPort movements;

    public ListAllMovementsUseCase(MovementQueryPort movements) {
        this.movements = Objects.requireNonNull(movements, "movements");
    }

    @Override
    public MovementList listAllMovements(MovementQuery query) {
        Objects.requireNonNull(query, "query");
        return MovementListBuilder.buildAll(movements.findLines(query.accountId(), query.range()), query);
    }
}
