package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.newWorkingDirectory;
import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.support.SyntheticData.removeWorkingDirectory;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcTest {

    private Path directory;

    @BeforeEach
    void newDirectory() {
        directory = newWorkingDirectory();
    }

    @AfterEach
    void removeDirectory() {
        removeWorkingDirectory(directory);
    }

    @Test
    void sqlFailureIsWrappedWithoutAnyBoundParameterValue() throws SQLException {
        SqliteDatabase database = SyntheticData.openDatabase(directory);

        try (Connection connection = database.connect()) {
            assertThatThrownBy(() -> Jdbc.update(connection,
                    "UPDATE no_such_table SET note = ? WHERE id = ?", "Titular Ficticio Apellido", "42"))
                    .isInstanceOf(SqliteAdapterException.class)
                    .hasMessageContaining("error code")
                    .hasMessageNotContaining("Titular")
                    .hasMessageNotContaining("42")
                    .hasCauseInstanceOf(SQLException.class);
        }
    }
}
