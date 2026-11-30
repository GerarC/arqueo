package io.github.gerarc.arqueo.application.transfer.utils;

import static io.github.gerarc.arqueo.application.transfer.utils.constants.TransferMatcherConstants.ORDER;

import io.github.gerarc.arqueo.application.transfer.model.Group;
import io.github.gerarc.arqueo.domain.transfer.model.TransferCandidate;
import io.github.gerarc.arqueo.domain.transfer.model.TransferPair;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Pairs movements that are the two sides of an internal transfer: same currency, same booking date, same
 * absolute amount, opposite signs, different accounts. Pure and deterministic.
 */
public final class TransferMatcher {

    private TransferMatcher() {
    }

    /**
     * Every outflow takes the first unused inflow of another account whose pair is not excluded; a movement is
     * used at most once; zero amounts are ignored.
     *
     * @param excludedPairs pairs that must not be produced (already stored, active or removed)
     */
    public static List<TransferPair> match(List<TransferCandidate> candidates, Set<TransferPair> excludedPairs) {
        Map<Group, List<TransferCandidate>> groups = new LinkedHashMap<>();
        for (TransferCandidate candidate : candidates) {
            if (candidate.amount().signum() != 0) {
                Group key = new Group(candidate.amount().currency(), candidate.date(),
                        candidate.amount().amount().abs());
                groups.computeIfAbsent(key, _ -> new ArrayList<>()).add(candidate);
            }
        }
        List<TransferPair> pairs = new ArrayList<>();
        for (List<TransferCandidate> group : groups.values()) {
            List<TransferCandidate> outflows = group.stream().filter(c -> c.amount().signum() < 0).sorted(ORDER)
                    .toList();
            List<TransferCandidate> inflows = group.stream().filter(c -> c.amount().signum() > 0).sorted(ORDER)
                    .toList();
            Set<UUID> usedInflows = new HashSet<>();
            for (TransferCandidate outflow : outflows) {
                for (TransferCandidate inflow : inflows) {
                    TransferPair pair = new TransferPair(outflow.movementId(), inflow.movementId());
                    if (!usedInflows.contains(inflow.movementId())
                            && !inflow.accountId().equals(outflow.accountId())
                            && !excludedPairs.contains(pair)) {
                        usedInflows.add(inflow.movementId());
                        pairs.add(pair);
                        break;
                    }
                }
            }
        }
        return pairs;
    }
}
