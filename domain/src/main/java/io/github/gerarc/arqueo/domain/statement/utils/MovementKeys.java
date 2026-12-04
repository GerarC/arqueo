package io.github.gerarc.arqueo.domain.statement.utils;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gives every transaction of a statement its {@link MovementKey}. Pure. */
public final class MovementKeys {

    private MovementKeys() {
    }

    /**
     * One key per transaction, in the same order. The occurrence counts, in list order, the rows with the
     * same date, amount (ignoring scale), currency and normalised description.
     */
    public static List<MovementKey> of(List<Transaction> transactions) {
        Map<String, Integer> seen = new HashMap<>();
        List<MovementKey> keys = new ArrayList<>(transactions.size());
        for (Transaction transaction : transactions) {
            String descriptionKey = TextNormalizer.key(transaction.description());
            MovementKey first = new MovementKey(transaction.date(), transaction.amount().amount(),
                    transaction.amount().currency().getCurrencyCode(), descriptionKey, 1);
            int occurrence = seen.merge(first.value(), 1, Integer::sum);
            keys.add(new MovementKey(first.date(), first.amount(), first.currency(), descriptionKey, occurrence));
        }
        return List.copyOf(keys);
    }
}
