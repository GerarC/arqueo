package io.github.gerarc.arqueo.application.importing.utils;

import io.github.gerarc.arqueo.domain.importing.model.DocumentIssue;
import io.github.gerarc.arqueo.domain.importing.model.OverlappingStatement;
import io.github.gerarc.arqueo.domain.importing.model.Severity;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.StatementPeriod;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.github.gerarc.arqueo.application.importing.utils.constants.OverlapCheckConstants.OVERLAP_MISMATCH;

/**
 * Compares a statement being imported with the stored statements of the same account that cover some of
 * the same days. In the shared window both must list the same movements (as a multiset of movement keys);
 * if not, a warning is produced and the import goes on. Pure.
 */
public final class OverlapCheck {

    private OverlapCheck() {
    }

    /**
     * @param period the period of the statement being imported
     * @param keys   the movement keys of the statement being imported
     * @param others the stored statements whose period overlaps it
     * @return one {@code OVERLAP_MISMATCH} warning per disagreeing statement (params: otherDocumentId, from,
     *         to, onlyInThis, onlyInOther); empty when they all agree
     */
    public static List<DocumentIssue> check(
            StatementPeriod period, List<MovementKey> keys, List<OverlappingStatement> others) {
        List<DocumentIssue> issues = new ArrayList<>();
        for (OverlappingStatement other : others) {
            LocalDate from = max(period.from(), other.period().from());
            LocalDate to = min(period.to(), other.period().to());
            if (to.isBefore(from)) {
                continue;
            }
            Map<String, Integer> mine = count(keys, from, to);
            Map<String, Integer> theirs = count(other.keys(), from, to);
            int onlyInThis = surplus(mine, theirs);
            int onlyInOther = surplus(theirs, mine);
            if (onlyInThis != 0 || onlyInOther != 0) {
                issues.add(new DocumentIssue(Severity.WARNING, OVERLAP_MISMATCH, Map.of(
                        "otherDocumentId", other.documentId().toString(),
                        "from", from.toString(),
                        "to", to.toString(),
                        "onlyInThis", String.valueOf(onlyInThis),
                        "onlyInOther", String.valueOf(onlyInOther))));
            }
        }
        return List.copyOf(issues);
    }

    private static Map<String, Integer> count(List<MovementKey> keys, LocalDate from, LocalDate to) {
        Map<String, Integer> counts = new HashMap<>();
        for (MovementKey key : keys) {
            if (!key.date().isBefore(from) && !key.date().isAfter(to)) {
                counts.merge(key.value(), 1, Integer::sum);
            }
        }
        return counts;
    }

    /** How many entries {@code a} has beyond those of {@code b}. */
    private static int surplus(Map<String, Integer> a, Map<String, Integer> b) {
        int total = 0;
        for (Map.Entry<String, Integer> entry : a.entrySet()) {
            total += Math.max(0, entry.getValue() - b.getOrDefault(entry.getKey(), 0));
        }
        return total;
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
