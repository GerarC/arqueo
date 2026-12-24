package io.github.gerarc.arqueo.domain.statement.model;

import io.github.gerarc.arqueo.domain.shared.utils.TextNormalizer;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Gatherer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Identity of a movement inside an account: lets the same movement be recognised when it appears in two
 * overlapping statements. The balance printed on the row is not part of it.
 *
 * @param date           the day of the movement
 * @param amount         signed amount; trailing zeros are stripped so the scale never changes the identity
 * @param currency       ISO 4217 code
 * @param descriptionKey the description normalised with {@code TextNormalizer.key}
 * @param occurrence     1-based position among the rows of one statement that are equal in every other field
 */
public record MovementKey(
        LocalDate date, BigDecimal amount, String currency, String descriptionKey, int occurrence) {

    public MovementKey {
        Objects.requireNonNull(date, "date");
        Objects.requireNonNull(amount, "amount");
        Objects.requireNonNull(currency, "currency");
        Objects.requireNonNull(descriptionKey, "descriptionKey");
        if (occurrence < 1) {
            throw new IllegalArgumentException("occurrence is 1-based");
        }
        amount = amount.signum() == 0 ? BigDecimal.ZERO : amount.stripTrailingZeros();
    }

    /** The same movement in another position among its equals. */
    public MovementKey withOccurrence(int position) {
        return new MovementKey(date, amount, currency, descriptionKey, position);
    }

    /** Canonical text: {@code date|amount|currency|descriptionKey|occurrence}. */
    public String value() {
        return date + "|" + amount.toPlainString() + "|" + currency + "|" + descriptionKey + "|" + occurrence;
    }

    /**
     * One key per transaction, in the same order. The occurrence counts, in list order, the rows with the
     * same date, amount (ignoring scale), currency and normalised description.
     */
    public static List<MovementKey> listOf(List<Transaction> transactions) {
        return transactions.stream()
                .map(MovementKey::first)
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
