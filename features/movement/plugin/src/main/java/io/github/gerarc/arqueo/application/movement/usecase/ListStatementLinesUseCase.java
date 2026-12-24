package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.domain.movement.api.ListStatementLinesServicePort;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/** Full lines of every live statement whose period overlaps the range; the caller filters by date. */
public final class ListStatementLinesUseCase implements ListStatementLinesServicePort {

    private final MovementQueryPort queries;

    public ListStatementLinesUseCase(MovementQueryPort queries) {
        this.queries = Objects.requireNonNull(queries, "queries");
    }

    @Override
    public List<StatementLine> listStatementLines(Optional<UUID> accountId, DateRange overlapping) {
        return queries.findLines(accountId, overlapping);
    }
}
