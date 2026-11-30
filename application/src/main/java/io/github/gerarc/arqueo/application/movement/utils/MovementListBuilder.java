package io.github.gerarc.arqueo.application.movement.utils;

import static io.github.gerarc.arqueo.application.movement.utils.constants.MovementListBuilderConstants.MAX_ROWS;

import io.github.gerarc.arqueo.application.movement.model.Group;
import io.github.gerarc.arqueo.application.movement.utils.constants.PrimarySourceOrderConstants;
import io.github.gerarc.arqueo.domain.movement.model.MovementList;
import io.github.gerarc.arqueo.domain.movement.model.MovementQuery;
import io.github.gerarc.arqueo.domain.movement.model.MovementView;
import io.github.gerarc.arqueo.domain.movement.model.StatementLine;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Turns statement lines into the movements of a query. Pure.
 *
 * <p>Lines dated outside the range are dropped, the rest are grouped by movement, the primary source of
 * each movement is chosen by {@link PrimarySourceOrderConstants}, the anomalies are found among all of them, the filter is
 * applied, the totals per currency are added up over everything the filter keeps and the result is sorted by date,
 * then primary file hash, then primary row. {@link #build} returns at most MAX_ROWS rows;
 * {@link #buildAll} returns every row (for an export).
 */
public final class MovementListBuilder {

    private MovementListBuilder() {
    }

    public static MovementList build(List<StatementLine> lines, MovementQuery query) {
        return build(lines, query, MAX_ROWS);
    }

    /** Every movement the filter keeps, with no cap. */
    public static MovementList buildAll(List<StatementLine> lines, MovementQuery query) {
        return build(lines, query, Integer.MAX_VALUE);
    }

    private static MovementList build(List<StatementLine> lines, MovementQuery query, int maxRows) {
        Map<UUID, List<StatementLine>> byMovement = new LinkedHashMap<>();
        for (StatementLine line : lines) {
            if (query.range().contains(line.date())
                    && query.accountId().map(id -> id.equals(line.accountId())).orElse(true)) {
                byMovement.computeIfAbsent(line.movementId(), _ -> new ArrayList<>()).add(line);
            }
        }
        List<Group> all = new ArrayList<>();
        for (List<StatementLine> sources : byMovement.values()) {
            List<StatementLine> ordered = sources.stream().sorted(PrimarySourceOrderConstants.COMPARATOR).toList();
            StatementLine primary = ordered.getFirst();
            MovementView view = new MovementView(primary.movementId(), primary.accountId(), primary.date(),
                    primary.amount(), primary.description(), primary.balanceAfter(),
                    ordered.stream().map(StatementLine::source).toList(), primary.type(), primary.internalTransfer(),
                    false, primary.categoryId());
            all.add(new Group(view, primary));
        }
        Set<UUID> anomalies = AnomalyDetector.anomalies(all.stream().map(Group::view).toList());
        List<Group> groups = new ArrayList<>();
        for (Group group : all) {
            MovementView marked = group.view().withAnomaly(anomalies.contains(group.view().movementId()));
            if (MovementFilters.matches(marked, query.filter())) {
                groups.add(new Group(marked, group.primary()));
            }
        }
        groups.sort(Comparator.comparing((Group g) -> g.view().date())
                .thenComparing(g -> g.primary().sha256())
                .thenComparingInt(g -> g.primary().rowOrdinal()));
        boolean truncated = groups.size() > maxRows;
        List<MovementView> rows = groups.stream().limit(maxRows).map(Group::view).toList();
        return new MovementList(rows, truncated,
                MovementTotalsCalculator.of(groups.stream().map(Group::view).toList()));
    }
}
