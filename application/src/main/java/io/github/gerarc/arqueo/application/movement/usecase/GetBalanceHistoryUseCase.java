package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.application.movement.utils.BalanceHistoryCalculator;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.GetBalanceHistoryServicePort;
import io.github.gerarc.arqueo.domain.movement.model.BalanceHistory;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.spi.StatementQueryPort;
import java.util.Optional;
import java.util.UUID;

/** Rebuilds how the balance of an account moved from its statements: the figures and the lines. */
public final class GetBalanceHistoryUseCase implements GetBalanceHistoryServicePort {

    private final MovementQueryPort movements;
    private final StatementQueryPort statements;

    public GetBalanceHistoryUseCase(MovementQueryPort movements, StatementQueryPort statements) {
        this.movements = movements;
        this.statements = statements;
    }

    @Override
    public BalanceHistory getBalanceHistory(UUID accountId, DateRange range) {
        return BalanceHistoryCalculator.calculate(
                accountId, range, statements.findOverviews(), movements.findLines(Optional.of(accountId), range));
    }
}
