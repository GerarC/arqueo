package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.keybinding.adapter;

import io.github.gerarc.arqueo.domain.keybinding.model.KeybindingOverride;
import io.github.gerarc.arqueo.domain.keybinding.model.Shortcut;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThat;

/** Keybinding choices survive the database, including "no shortcut"; a reset forgets them. */
class KeybindingAdapterTest {

    private static final Instant AT = Instant.parse("2031-01-01T10:00:00Z");

    private Path directory;
    private KeybindingCommandAdapter commands;
    private KeybindingQueryAdapter queries;

    @BeforeEach
    void newDatabase() {
        directory = newWorkingDirectory();
        SqliteDatabase database = SyntheticData.openDatabase(directory);
        commands = new KeybindingCommandAdapter(database);
        queries = new KeybindingQueryAdapter(database);
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void aChoiceIsReplacedNotDuplicatedAndARemovedShortcutIsKept() {
        commands.save(new KeybindingOverride("view.one", Optional.of(Shortcut.parse("ctrl+KeyJ"))), AT);
        commands.save(new KeybindingOverride("view.one", Optional.of(Shortcut.parse("ctrl+KeyL"))), AT);
        commands.save(new KeybindingOverride("view.two", Optional.empty()), AT);

        assertThat(queries.findAll()).containsExactly(
                new KeybindingOverride("view.one", Optional.of(Shortcut.parse("ctrl+KeyL"))),
                new KeybindingOverride("view.two", Optional.empty()));
    }

    @Test
    void deletingOneOrAllForgetsTheChoices() {
        commands.save(new KeybindingOverride("view.one", Optional.of(Shortcut.parse("ctrl+KeyJ"))), AT);
        commands.save(new KeybindingOverride("view.two", Optional.empty()), AT);

        commands.delete("view.one", AT);
        assertThat(queries.findAll()).extracting(KeybindingOverride::actionId).containsExactly("view.two");

        commands.deleteAll(AT);
        assertThat(queries.findAll()).isEmpty();
    }
}
