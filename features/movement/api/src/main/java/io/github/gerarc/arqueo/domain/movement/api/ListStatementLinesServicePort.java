package io.github.gerarc.arqueo.domain.movement.api;

import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.shared.model.DateRange;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Full lines of every live statement whose period overlaps the range; the caller filters by date. */
public interface ListStatementLinesServicePort {

    List<StatementLine> listStatementLines(Optional<UUID> accountId, DateRange overlapping);
}
