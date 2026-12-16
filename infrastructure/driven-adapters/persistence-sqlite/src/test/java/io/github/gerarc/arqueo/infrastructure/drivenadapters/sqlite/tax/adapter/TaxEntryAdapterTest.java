package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.tax.adapter;

import io.github.gerarc.arqueo.domain.shared.model.Money;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntry;
import io.github.gerarc.arqueo.domain.taxentry.model.TaxEntryBlock;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** The manual tax entries (V0007): written, read by year in insertion order, and soft-deleted. */
class TaxEntryAdapterTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");

    private Path directory;
    private TaxEntryCommandAdapter commands;
    private TaxEntryQueryAdapter queries;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new TaxEntryCommandAdapter(database);
        queries = new TaxEntryQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static TaxEntry entry(int year, TaxEntryBlock block, String concept, String usd) {
        return new TaxEntry(UUID.randomUUID(), year, block, concept,
                new Money(new BigDecimal(usd), Currency.getInstance("USD")), "invoice 1");
    }

    @Test
    void savedEntriesAreReadByYearInOrderAndExactAmountIsKept() {
        TaxEntry first = entry(2030, TaxEntryBlock.ASSET, "first", "1234.50");
        TaxEntry second = entry(2030, TaxEntryBlock.DEBT, "second", "10");
        commands.save(first, AT);
        commands.save(second, AT.plusSeconds(1));
        commands.save(entry(2031, TaxEntryBlock.ASSET, "other year", "1"), AT);

        assertThat(queries.findByYear(2030)).containsExactly(first, second);
    }

    @Test
    void updatedEntryKeepsItsPlaceAndReplacesEveryField() {
        TaxEntry original = entry(2030, TaxEntryBlock.ASSET, "before", "5");
        commands.save(original, AT);
        TaxEntry changed = new TaxEntry(original.id(), 2030, TaxEntryBlock.DEBT, "after",
                new Money(new BigDecimal("7.25"), Currency.getInstance("COP")), "new note");

        commands.update(changed, AT.plusSeconds(5));

        assertThat(queries.findByYear(2030)).containsExactly(changed);
    }

    @Test
    void removedEntryDisappearsFromTheList() {
        TaxEntry kept = entry(2030, TaxEntryBlock.ASSET, "kept", "5");
        TaxEntry gone = entry(2030, TaxEntryBlock.ASSET, "gone", "6");
        commands.save(kept, AT);
        commands.save(gone, AT.plusSeconds(1));

        commands.remove(gone.id(), AT.plusSeconds(2));

        assertThat(queries.findByYear(2030)).containsExactly(kept);
    }
}
