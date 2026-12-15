package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.classification.adapter;

import io.github.gerarc.arqueo.domain.classification.model.ClassificationRule;
import io.github.gerarc.arqueo.domain.classification.model.MatchMode;
import io.github.gerarc.arqueo.domain.classification.model.RuleSign;
import io.github.gerarc.arqueo.domain.statement.model.TransactionType;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** The amount and day conditions survive the database; a rule without them reads back with none. */
class ClassificationRuleConditionsTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");

    private Path directory;
    private ClassificationRuleCommandAdapter commands;
    private ClassificationRuleQueryAdapter queries;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new ClassificationRuleCommandAdapter(database);
        queries = new ClassificationRuleQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    private static ClassificationRule rule(Optional<BigDecimal> min, Optional<BigDecimal> max,
            Optional<Integer> day) {
        return new ClassificationRule(UUID.randomUUID(), 1, true, false, MatchMode.CONTAINS, "RENT",
                Optional.empty(), Optional.empty(), RuleSign.ANY, Optional.of(TransactionType.PURCHASE),
                Optional.empty(), min, max, day);
    }

    @Test
    void conditionsRoundTripThroughInsertAndUpdate() {
        ClassificationRule inserted = rule(Optional.of(new BigDecimal("100.50")), Optional.empty(),
                Optional.of(5));
        commands.insert(inserted, AT);

        assertThat(queries.find(inserted.id())).hasValueSatisfying(read -> {
            assertThat(read.minAmount()).contains(new BigDecimal("100.50"));
            assertThat(read.maxAmount()).isEmpty();
            assertThat(read.dayOfMonth()).contains(5);
        });

        ClassificationRule changed = new ClassificationRule(inserted.id(), 1, true, false, MatchMode.CONTAINS, "RENT",
                Optional.empty(), Optional.empty(), RuleSign.ANY, Optional.of(TransactionType.PURCHASE),
                Optional.empty(), Optional.empty(), Optional.of(new BigDecimal("900")), Optional.empty());
        commands.update(changed, AT.plusSeconds(1));

        assertThat(queries.find(inserted.id())).hasValueSatisfying(read -> {
            assertThat(read.minAmount()).isEmpty();
            assertThat(read.maxAmount()).contains(new BigDecimal("900"));
            assertThat(read.dayOfMonth()).isEmpty();
        });
    }
}
