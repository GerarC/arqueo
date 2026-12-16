package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.application.movement.utils.MovementListBuilder;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;

/** Finds the movements of one account, or of all accounts, in a range of days. */
public final class QueryMovementsUseCase implements QueryMovementsServicePort {

    private final MovementQueryPort movements;

    public QueryMovementsUseCase(MovementQueryPort movements) {
        this.movements = movements;
    }

    @Override
    public MovementList queryMovements(MovementQuery query) {
        return MovementListBuilder.build(movements.findLines(query.accountId(), query.range()), query);
    }
}
