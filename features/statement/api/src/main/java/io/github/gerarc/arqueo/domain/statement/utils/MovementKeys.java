package io.github.gerarc.arqueo.domain.statement.utils;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Gatherer;

/**
 * Gives every transaction of a statement its {@link MovementKey}. Pure.
 */
public final class MovementKeys {

    private MovementKeys() {
    }

    /**
     * One key per transaction, in the same order. The occurrence counts, in list order, the rows with the
     * same date, amount (ignoring scale), currency and normalised description.
     */
    public static List<MovementKey> of(List<Transaction> transactions) {
        return transactions.stream()
                .map(MovementKeys::first)
                .gather(numberingRepeats())
                .toList();
    }

    private static MovementKey first(Transaction transaction) {
        return new MovementKey(transaction.date(), transaction.amount().amount(),
                transaction.amount().currency().getCurrencyCode(),
                TextNormalizer.key(transaction.description()), 1);
    }

    /** Numbers equal movements 1, 2, 3 and so on, in document order. */
    private static Gatherer<MovementKey, ?, MovementKey> numberingRepeats() {
        return Gatherer.ofSequential(
                () -> new HashMap<String, Integer>(),
                (seen, key, downstream) ->
                        downstream.push(key.withOccurrence(seen.merge(key.value(), 1, Integer::sum))));
    }
}
