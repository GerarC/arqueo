package io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.database;

import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.exception.SqliteAdapterException;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migrations;
import io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.migration.Migrator;
import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;

import static io.github.gerarc.arqueo.infrastructure.drivenadapters.sqlite.shared.utils.constants.SqliteDatabaseConstants.BUSY_TIMEOUT_MILLIS;

/** A SQLite database file. Every call to {@link #connect()} opens a new connection with the standard pragmas. */
public final class SqliteDatabase {

    private final System.Logger log = System.getLogger(SqliteDatabase.class.getName());
    private final Path file;
    private final String url;
    private final SQLiteConfig config;
    private final SqliteJdbi jdbi;

    private SqliteDatabase(Path file) {
        this.file = file.toAbsolutePath();
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
        SQLiteConfig sqliteConfig = new SQLiteConfig();
        sqliteConfig.enforceForeignKeys(true);
        sqliteConfig.setJournalMode(SQLiteConfig.JournalMode.WAL);
        sqliteConfig.setSynchronous(SQLiteConfig.SynchronousMode.NORMAL);
        sqliteConfig.setBusyTimeout(BUSY_TIMEOUT_MILLIS);
        this.config = sqliteConfig;
        this.jdbi = new SqliteJdbi(this::connect);
    }

    /** Creates the parent folders, opens the file (creating it when absent) and applies pending migrations. */
    public static SqliteDatabase open(Path file) {
        Objects.requireNonNull(file, "file");
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException e) {
            throw new SqliteAdapterException("Cannot create the database folder", e);
        }
        SqliteDatabase database = new SqliteDatabase(file);
        new Migrator(database, Migrations.all()).migrate();
        database.log.log(System.Logger.Level.INFO, "Database opened");
        return database;
    }

    /** Opens a file without applying any migration: the caller owns its schema (a plugin's private database). */
    public static SqliteDatabase openUnmigrated(Path file) {
        Objects.requireNonNull(file, "file");
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
        } catch (IOException e) {
            throw new SqliteAdapterException("Cannot create the database folder", e);
        }
        return new SqliteDatabase(file);
    }

    /** The SQL access of this database: handles on fresh connections, failures without SQL or values. */
    public SqliteJdbi jdbi() {
        return jdbi;
    }

    /** The file this database lives in. */
    public Path file() {
        return file;
    }

    /** Opens a new connection; the caller closes it. */
    public Connection connect() {
        try {
            return config.createConnection(url);
        } catch (SQLException e) {
            throw new SqliteAdapterException(
                    "Cannot open the SQLite database (error code " + e.getErrorCode() + ")", e);
        }
    }
}
