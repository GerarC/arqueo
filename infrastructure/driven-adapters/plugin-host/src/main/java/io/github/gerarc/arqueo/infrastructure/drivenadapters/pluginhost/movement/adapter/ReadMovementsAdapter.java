package io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.movement.adapter;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.movement.adapter.ReadMovementsAdapter;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.QueryMovementsServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementDirection;
import io.github.gerarc.arqueo.domain.movement.model.MovementFilter;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementPage;
import io.github.gerarc.arqueo.pluginapi.domain.movement.model.MovementRequest;
import io.github.gerarc.arqueo.pluginapi.domain.movement.api.ReadMovementsServicePort;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.pluginhost.movement.mapper.MovementInfoMapper;

import java.util.Optional;

/** What a plugin sees of the movements: the read port of the application, in the contract's model. */
public final class ReadMovementsAdapter implements ReadMovementsServicePort {

    private final QueryMovementsServicePort movements;

    public ReadMovementsAdapter(QueryMovementsServicePort movements) {
        this.movements = movements;
    }

    @Override
    public MovementPage movements(MovementRequest request) {
        MovementFilter filter = new MovementFilter(request.text().filter(text -> !text.isBlank()),
                MovementDirection.ALL);
        MovementList list = movements.queryMovements(
                new MovementQuery(Optional.empty(), new DateRange(request.from(), request.to()), filter));
        return new MovementPage(list.rows().stream().map(MovementInfoMapper::toContract).toList(), list.truncated());
    }
}
