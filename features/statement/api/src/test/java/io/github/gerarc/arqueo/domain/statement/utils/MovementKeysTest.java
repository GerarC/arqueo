package io.github.gerarc.arqueo.domain.statement.utils;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.shared.model.SourceRef;
import io.github.gerarc.arqueo.domain.statement.model.MovementKey;
import io.github.gerarc.arqueo.domain.statement.model.Transaction;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class MovementKeysTest {

    private static final String HASH = "a".repeat(64);
    private static final LocalDate DAY = LocalDate.of(2026, 3, 4);

    private static Transaction row(LocalDate date, Money amount, String description, int line) {
        return new Transaction(date, amount, description, TransactionType.PURCHASE, Optional.empty(),
                Optional.empty(), new SourceRef(HASH, 1, line));
    }

    private static Transaction row(LocalDate date, String amount, String description, int line) {
        return row(date, Money.of(amount, "COP"), description, line);
    }

    @Test
    void identicalRepeatedRowsGetOccurrencesOneAndTwo() {
        List<MovementKey> keys = MovementKey.listOf(List.of(
                row(DAY, "-1500.00", "Cafe Ejemplo", 1),
                row(DAY, "-1500.00", "Cafe Ejemplo", 2)));

        assertThat(keys).extracting(MovementKey::occurrence).containsExactly(1, 2);
        assertThat(keys.get(0).value()).isNotEqualTo(keys.get(1).value());
    }

    @Test
    void descriptionsThatDifferOnlyInSpacesAccentsOrCaseGiveTheSameKey() {
        MovementKey plain = MovementKey.listOf(List.of(row(DAY, "-200", "Pago Tarjeta Ejemplo", 1))).get(0);
        MovementKey spaced = MovementKey.listOf(List.of(row(DAY, "-200", "  pago   TARJETA ejémplo ", 1))).get(0);
        MovementKey accented = MovementKey.listOf(List.of(row(DAY, "-200", "PAGO TARJETA EJEMPLO", 1))).get(0);

        assertThat(spaced).isEqualTo(plain);
        assertThat(accented).isEqualTo(plain);
    }

    @Test
    void amountsWithDifferentScaleGiveTheSameKey() {
        MovementKey withoutDecimals = MovementKey.listOf(List.of(
                new Transaction(DAY, Money.of("5", "COP"), "Interes", TransactionType.INTEREST, Optional.empty(),
                        Optional.empty(), new SourceRef(HASH, 1, 1)))).get(0);
        MovementKey withDecimals = MovementKey.listOf(List.of(
                new Transaction(DAY, Money.of("5.00", "COP"), "Interes", TransactionType.INTEREST, Optional.empty(),
                        Optional.empty(), new SourceRef(HASH, 1, 1)))).get(0);

        assertThat(withDecimals).isEqualTo(withoutDecimals);
        assertThat(withDecimals.value()).isEqualTo(withoutDecimals.value());
    }

    @Test
    void keepsTheSizeAndTheOrderOfTheTransactions() {
        List<Transaction> transactions = List.of(
                row(DAY, "-10", "First", 1),
                row(DAY.plusDays(1), "-20", "Second", 2),
                row(DAY.plusDays(2), "30", "Third", 3));

        List<MovementKey> keys = MovementKey.listOf(transactions);

        assertThat(keys).hasSize(3);
        assertThat(keys).extracting(MovementKey::date)
                .containsExactly(DAY, DAY.plusDays(1), DAY.plusDays(2));
        assertThat(keys).extracting(MovementKey::descriptionKey)
                .containsExactly("FIRST", "SECOND", "THIRD");
    }

    @Test
    void anEmptyStatementGivesNoKeys() {
        assertThat(MovementKey.listOf(List.of())).isEmpty();
    }

    @Test
    void differentDateOrAmountGivesADifferentKey() {
        String base = MovementKey.listOf(List.of(row(DAY, "-100", "Compra", 1))).get(0).value();
        String otherDate = MovementKey.listOf(List.of(row(DAY.plusDays(1), "-100", "Compra", 1))).get(0).value();
        String otherAmount = MovementKey.listOf(List.of(row(DAY, "-101", "Compra", 1))).get(0).value();

        assertThat(otherDate).isNotEqualTo(base);
        assertThat(otherAmount).isNotEqualTo(base);
    }

    @Test
    void rowsWithTheSameDescriptionAfterNormalisationAreCountedAsOccurrences() {
        List<MovementKey> keys = MovementKey.listOf(List.of(
                row(DAY, "-50", "Compra", 1),
                row(DAY, "-50", "COMPRA", 2),
                row(DAY, "-50", "Compra", 3)));

        assertThat(keys).extracting(MovementKey::occurrence).containsExactly(1, 2, 3);
    }
}
