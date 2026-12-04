package io.github.gerarc.arqueo.application.movement.usecase;

import io.github.gerarc.arqueo.application.analytics.utils.FlowClassifier;
import io.github.gerarc.arqueo.domain.analytics.model.FlowKind;
import io.github.gerarc.arqueo.domain.analytics.model.FlowRow;
import io.github.gerarc.arqueo.domain.analytics.spi.AnalyticsQueryPort;
import io.github.gerarc.arqueo.domain.coverage.model.DateRange;
import io.github.gerarc.arqueo.domain.movement.api.GetMovementDetailServicePort;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetail;
import io.github.gerarc.arqueo.domain.movement.model.MovementDetailQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementSourceDetail;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import io.github.gerarc.arqueo.domain.movement.spi.MovementQueryPort;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Builds the detail of one movement: every line of every live statement that lists it (they come ordered as the
 * primary source is chosen, ADR 0018) plus its type and how the analytics count it.
 */
public final class GetMovementDetailUseCase implements GetMovementDetailServicePort {

    private final MovementQueryPort movements;
    private final AnalyticsQueryPort analytics;

    public GetMovementDetailUseCase(MovementQueryPort movements, AnalyticsQueryPort analytics) {
        this.movements = Objects.requireNonNull(movements, "movements");
        this.analytics = Objects.requireNonNull(analytics, "analytics");
    }

    @Override
    public Optional<MovementDetail> getMovementDetail(MovementDetailQuery query) {
        Objects.requireNonNull(query, "query");
        DateRange day = new DateRange(query.date(), query.date());
        List<StatementLine> lines = movements.findLines(Optional.of(query.accountId()), day).stream()
                .filter(line -> line.movementId().equals(query.movementId())).toList();
        if (lines.isEmpty()) {
            return Optional.empty();
        }
        StatementLine primary = lines.getFirst();
        Optional<FlowRow> flow = analytics.findFlowRows(primary.amount().currency(), day).stream()
                .filter(row -> row.movementId().equals(query.movementId())).findFirst();
        TransactionType type = flow.map(FlowRow::type).orElse(TransactionType.UNCLASSIFIED);
        boolean internal = flow.map(FlowRow::inInternalTransfer).orElse(false);
        FlowKind kind = flow.map(FlowClassifier::classify)
                .orElse(primary.amount().signum() > 0 ? FlowKind.INCOME : FlowKind.EXPENSE);
        List<MovementSourceDetail> sources = lines.stream()
                .map(line -> new MovementSourceDetail(line.source(), line.periodFrom(), line.description(),
                        line.balanceAfter()))
                .toList();
        return Optional.of(new MovementDetail(primary.movementId(), primary.accountId(), primary.date(),
                primary.amount(), type, kind, internal, sources,
                flow.flatMap(FlowRow::categoryId)));
    }
}
