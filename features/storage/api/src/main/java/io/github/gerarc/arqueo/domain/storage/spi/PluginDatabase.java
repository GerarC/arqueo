package io.github.gerarc.arqueo.domain.storage.spi;

import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The private database of one plugin: its own tables, in its own file. Unqualified names always mean its own tables. When
 * the plugin asked to read the application data, those tables are visible read-only under the prefix {@code app.}.
 */
public interface PluginDatabase {

    /** Runs an insert, update, delete or DDL statement; returns the number of rows changed. */
    int execute(String sql, Object... params);

    /** Runs a query; each row maps column label to value. */
    List<Map<String, Object>> query(String sql, Object... params);

    /** Runs the work in one transaction: everything is committed together, or nothing is. */
    <T> T transaction(Supplier<T> work);
}
