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

import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** The order the rules are tried in: the rules the user wrote first, the predefined ones after them. */
class ClassificationRuleOrderTest {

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

    private static ClassificationRule rule(int priority, boolean builtin, String pattern) {
        return new ClassificationRule(UUID.randomUUID(), priority, true, builtin, MatchMode.CONTAINS, pattern,
                Optional.empty(), Optional.empty(), RuleSign.OUT, Optional.of(TransactionType.PURCHASE),
                Optional.empty());
    }

    @Test
    void aRuleTheUserWroteIsTriedBeforeAPredefinedOneEvenWithAHigherPriorityNumber() {
        commands.insert(rule(1, true, "PREDEFINED ONE"), AT);
        commands.insert(rule(2, true, "PREDEFINED TWO"), AT);
        commands.insert(rule(26, false, "MINE LATE"), AT);
        commands.insert(rule(25, false, "MINE EARLY"), AT);

        assertThat(queries.findAll()).extracting(ClassificationRule::pattern)
                .containsExactly("MINE EARLY", "MINE LATE", "PREDEFINED ONE", "PREDEFINED TWO");
    }
}
