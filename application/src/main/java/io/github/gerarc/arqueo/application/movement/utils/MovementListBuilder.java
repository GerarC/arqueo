package io.github.gerarc.arqueo.application.movement.utils;

import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Turns statement lines into the movements of a query. Pure.
 *
 * <p>Lines dated outside the range are dropped, the rest are grouped by movement, the primary source of
 * each movement is chosen by {@link PrimarySourceOrder}, the filter is applied and the result is sorted
 * by date, then primary file hash, then primary row. At most {@value #MAX_ROWS} rows are returned.
 */
public final class MovementListBuilder {

    /** Upper bound of rows in one result; beyond it the result is marked truncated. */
    public static final int MAX_ROWS = 5000;

    private MovementListBuilder() {
    }

    public static MovementList build(List<StatementLine> lines, MovementQuery query) {
        Map<UUID, List<StatementLine>> byMovement = new LinkedHashMap<>();
        for (StatementLine line : lines) {
            if (query.range().contains(line.date())
                    && query.accountId().map(id -> id.equals(line.accountId())).orElse(true)) {
                byMovement.computeIfAbsent(line.movementId(), id -> new ArrayList<>()).add(line);
            }
        }
        List<Group> groups = new ArrayList<>();
        for (List<StatementLine> sources : byMovement.values()) {
            List<StatementLine> ordered = sources.stream().sorted(PrimarySourceOrder.COMPARATOR).toList();
            StatementLine primary = ordered.get(0);
            MovementView view = new MovementView(primary.movementId(), primary.accountId(), primary.date(),
                    primary.amount(), primary.description(), primary.balanceAfter(),
                    ordered.stream().map(StatementLine::source).toList());
            if (MovementFilters.matches(view, query.filter())) {
                groups.add(new Group(view, primary));
            }
        }
        groups.sort(Comparator.comparing((Group g) -> g.view().date())
                .thenComparing(g -> g.primary().sha256())
                .thenComparingInt(g -> g.primary().rowOrdinal()));
        boolean truncated = groups.size() > MAX_ROWS;
        List<MovementView> rows = groups.stream().limit(MAX_ROWS).map(Group::view).toList();
        return new MovementList(rows, truncated);
    }

    private record Group(MovementView view, StatementLine primary) {
    }
}
