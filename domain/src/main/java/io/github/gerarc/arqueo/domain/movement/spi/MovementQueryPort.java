package io.github.gerarc.arqueo.domain.movement.spi;

import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** Pure reads of the movements of stored statements. */
public interface MovementQueryPort {

    /**
     * Full lines of every live statement whose period overlaps the range. Live means the document is
     * imported and nothing involved is soft-deleted. Ordered by statement period start, document hash,
     * statement ordinal and row ordinal. Lines dated outside the range are included: the caller filters
     * by date.
     *
     * @param accountId   the account, or empty for all accounts
     * @param overlapping inclusive days the statement period must overlap
     */
    List<StatementLine> findLines(Optional<UUID> accountId, DateRange overlapping);
}
