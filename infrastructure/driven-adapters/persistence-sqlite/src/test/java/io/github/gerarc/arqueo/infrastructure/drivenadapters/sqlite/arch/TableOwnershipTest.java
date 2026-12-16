package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.arch;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.nio.file.Path;
import org.jdbi.v3.core.Handle;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

/** Keeps every table owned and every foreign key pointing only to tables of owners below it. */
class TableOwnershipTest {

    private Path dir;

    @BeforeEach
    void createFolder() {
        dir = SyntheticData.newWorkingDirectory();
    }

    @AfterEach
    void removeFolder() {
        SyntheticData.removeWorkingDirectory(dir);
    }

    private List<String> tables(Handle handle) {
        return handle.select("SELECT name FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'"
                + " AND name <> 'schema_version'").mapTo(String.class).list();
    }

    @Test
    void everyTableOfTheMigratedSchemaHasAnOwner() throws Exception {
        SqliteDatabase database = SqliteDatabase.open(dir.resolve("arqueo.db"));
        try (Handle handle = org.jdbi.v3.core.Jdbi.create(database::connect).open()) {
            assertThat(tables(handle)).allSatisfy(table -> assertThat(TableOwnership.OWNER).containsKey(table));
        }
    }

    @Test
    void everyOwnedTableStillExists() throws Exception {
        SqliteDatabase database = SqliteDatabase.open(dir.resolve("arqueo.db"));
        try (Handle handle = org.jdbi.v3.core.Jdbi.create(database::connect).open()) {
            assertThat(tables(handle)).containsExactlyInAnyOrderElementsOf(TableOwnership.OWNER.keySet());
        }
    }

    @Test
    void foreignKeysPointOnlyToTheSameOwnerOrToOwnersBelow() throws Exception {
        SqliteDatabase database = SqliteDatabase.open(dir.resolve("arqueo.db"));
        List<String> violations = new ArrayList<>();
        try (Handle handle = org.jdbi.v3.core.Jdbi.create(database::connect).open()) {
            for (String table : tables(handle)) {
                List<String> targets = handle.select("SELECT \"table\" FROM pragma_foreign_key_list('" + table + "')")
                        .mapTo(String.class).list();
                String owner = TableOwnership.OWNER.get(table);
                Set<String> allowed = TableOwnership.MAY_REFERENCE.get(owner);
                for (String target : targets) {
                    String targetOwner = TableOwnership.OWNER.get(target);
                    if (!targetOwner.equals(owner) && !allowed.contains(targetOwner)) {
                        violations.add(table + " (" + owner + ") -> " + target + " (" + targetOwner + ")");
                    }
                }
            }
        }
        assertThat(violations).isEmpty();
    }
}
