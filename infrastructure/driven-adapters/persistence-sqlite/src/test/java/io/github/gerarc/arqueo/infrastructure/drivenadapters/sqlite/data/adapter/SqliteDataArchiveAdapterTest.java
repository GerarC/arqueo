package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.data.adapter;

import io.github.gerarc.arqueo.domain.data.exception.BackupException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database.SqliteDatabase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SqliteDataArchiveAdapterTest {

    @TempDir
    Path folder;

    @Test
    void aBackupReplacesTheDataAtTheNextStartAndTheOldDataIsKept() throws IOException {
        Path file = folder.resolve("data.db");
        SqliteDatabase database = SqliteDatabase.open(file);
        database.jdbi().useHandle(handle -> handle.execute("CREATE TABLE marker (value TEXT)"));
        SqliteDataArchiveAdapter archive = new SqliteDataArchiveAdapter(database);
        Path backup = folder.resolve("copy.db");
        archive.write(backup);
        database.jdbi().useHandle(handle -> handle.execute("INSERT INTO marker VALUES ('after')"));

        archive.stageRestore(backup);
        PendingRestore.apply(file, folder.resolve("backups"));

        int rows = SqliteDatabase.open(file).jdbi()
                .withHandle(handle -> handle.createQuery("SELECT count(*) FROM marker").mapTo(Integer.class).one());
        assertThat(rows).isZero();
        assertThat(archive.lastWritten()).isPresent();
        assertThat(folder.resolve("backups")).isNotEmptyDirectory();
    }

    @Test
    void aFileThatIsNotABackupIsRefused() throws IOException {
        SqliteDataArchiveAdapter archive = new SqliteDataArchiveAdapter(SqliteDatabase.open(folder.resolve("data.db")));
        Path other = Files.writeString(folder.resolve("notes.db"), "not a database");

        assertThatThrownBy(() -> archive.stageRestore(other)).isInstanceOf(BackupException.class);
    }
}
