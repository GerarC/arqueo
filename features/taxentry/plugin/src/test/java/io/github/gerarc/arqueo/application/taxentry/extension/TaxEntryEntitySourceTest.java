package io.github.gerarc.arqueo.application.taxentry.extension;

import io.github.gerarc.arqueo.application.taxentry.extension.TaxEntryEntitySource;
import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaxEntryEntitySourceTest {

    @Test
    void entriesBecomeRowsWithTheirCurrencyAndTheFreeTextFieldsAreSensitive() {
        TaxEntry entry = new TaxEntry(UUID.randomUUID(), 2025, TaxEntryBlock.DEBT, "Invented loan",
                Money.of("1200", "COP"), "ref-1");
        TaxEntryEntitySource source = new TaxEntryEntitySource(List::of, year -> List.of(entry));

        assertThat(source.descriptor().fields()).filteredOn(field -> field.sensitive())
                .extracting(field -> field.name()).containsExactlyInAnyOrder("concept", "reference");
        assertThat(source.rows()).singleElement().satisfies(row -> {
            assertThat((BigDecimal) row.get("amount")).isEqualByComparingTo("1200");
            assertThat(row.get("currency")).isEqualTo("COP");
            assertThat(row.get("block")).isEqualTo("DEBT");
        });
    }
}
